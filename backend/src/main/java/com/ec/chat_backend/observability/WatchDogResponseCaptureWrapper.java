package com.ec.chat_backend.observability;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Copies response bytes to the real client while retaining a bounded sample for WatchDog.
 *
 * <p>The response is never delayed until logging completes. The digest and byte count
 * cover the complete response even when the retained sample is truncated.
 */
final class WatchDogResponseCaptureWrapper extends HttpServletResponseWrapper {

    private final long maxBodyBytes;
    private final ByteArrayOutputStream captured = new ByteArrayOutputStream();
    private final MessageDigest digest;
    private long totalBytes;
    private boolean truncated;
    private boolean outputStreamRequested;
    private boolean writerRequested;
    private ServletOutputStream outputStream;
    private PrintWriter writer;

    /**
     * Creates a response wrapper with a bounded in-memory sample.
     *
     * @param response original servlet response
     * @param maxBodyBytes maximum retained bytes; zero means unlimited
     */
    WatchDogResponseCaptureWrapper(HttpServletResponse response, long maxBodyBytes) {
        super(response);
        if (maxBodyBytes < 0) {
            throw new IllegalArgumentException("maxBodyBytes must not be negative");
        }
        this.maxBodyBytes = maxBodyBytes;
        try {
            this.digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is required by the Java runtime", exception);
        }
    }

    /** @return a copy of the retained response-body prefix */
    byte[] getCapturedBody() {
        return captured.toByteArray();
    }

    /** @return total response-body bytes written to the client */
    long getTotalBytes() {
        return totalBytes;
    }

    /** @return whether the retained response-body sample was truncated */
    boolean isTruncated() {
        return truncated;
    }

    /** @return SHA-256 of the complete response body */
    String getBodySha256() {
        try {
            return HexFormat.of().formatHex(((MessageDigest) digest.clone()).digest());
        } catch (CloneNotSupportedException exception) {
            throw new IllegalStateException("SHA-256 provider does not support digest snapshots", exception);
        }
    }

    /**
     * Flushes any writer buffer before the filter records the response.
     *
     * @throws IOException if the underlying response stream cannot be flushed
     */
    void flushCaptured() throws IOException {
        if (writer != null) {
            writer.flush();
        }
        if (outputStream != null) {
            outputStream.flush();
        }
    }

    @Override
    public ServletOutputStream getOutputStream() throws IOException {
        if (writerRequested) {
            throw new IllegalStateException("getWriter() has already been called for this response");
        }
        outputStreamRequested = true;
        if (outputStream == null) {
            outputStream = createTeeOutputStream();
        }
        return outputStream;
    }

    @Override
    public PrintWriter getWriter() throws IOException {
        if (outputStreamRequested) {
            throw new IllegalStateException("getOutputStream() has already been called for this response");
        }
        writerRequested = true;
        if (writer == null) {
            String encoding = getCharacterEncoding();
            Charset charset;
            try {
                charset = encoding == null ? StandardCharsets.UTF_8 : Charset.forName(encoding);
            } catch (Exception exception) {
                charset = StandardCharsets.UTF_8;
            }
            writer = new PrintWriter(new OutputStreamWriter(createTeeOutputStream(), charset));
        }
        return writer;
    }

    @Override
    public void flushBuffer() throws IOException {
        flushCaptured();
        super.flushBuffer();
    }

    @Override
    public void resetBuffer() {
        super.resetBuffer();
        clearCapture();
    }

    @Override
    public void reset() {
        super.reset();
        clearCapture();
    }

    @Override
    public void sendError(int status) throws IOException {
        clearCapture();
        super.sendError(status);
    }

    @Override
    public void sendError(int status, String message) throws IOException {
        clearCapture();
        super.sendError(status, message);
    }

    @Override
    public void sendRedirect(String location) throws IOException {
        clearCapture();
        super.sendRedirect(location);
    }

    private ServletOutputStream createTeeOutputStream() throws IOException {
        ServletOutputStream delegate = super.getOutputStream();
        return new ServletOutputStream() {
            @Override
            public void write(int value) throws IOException {
                delegate.write(value);
                digest.update((byte) value);
                totalBytes++;
                if (isTextualContentType()) {
                    long remaining = maxBodyBytes == 0 ? 1 : Math.max(0, maxBodyBytes - captured.size());
                    if (maxBodyBytes == 0 || remaining > 0) {
                        captured.write(value);
                    } else {
                        truncated = true;
                    }
                }
            }

            @Override
            public void write(byte[] bytes, int offset, int length) throws IOException {
                delegate.write(bytes, offset, length);
                capture(bytes, offset, length);
            }

            @Override
            public void flush() throws IOException {
                delegate.flush();
            }

            @Override
            public void close() throws IOException {
                delegate.close();
            }

            @Override
            public boolean isReady() {
                return delegate.isReady();
            }

            @Override
            public void setWriteListener(WriteListener listener) {
                delegate.setWriteListener(listener);
            }
        };
    }

    private void capture(byte[] bytes, int offset, int length) {
        digest.update(bytes, offset, length);
        totalBytes += length;
        if (!isTextualContentType()) {
            return;
        }

        int retained = length;
        if (maxBodyBytes > 0) {
            long remaining = Math.max(0, maxBodyBytes - captured.size());
            retained = (int) Math.min(length, remaining);
        }
        if (retained > 0) {
            captured.write(bytes, offset, retained);
        }
        if (retained < length) {
            truncated = true;
        }
    }

    private boolean isTextualContentType() {
        String contentType = getContentType();
        if (contentType == null) {
            return false;
        }
        String normalized = contentType.toLowerCase(java.util.Locale.ROOT);
        return normalized.startsWith("text/")
                || normalized.contains("application/json")
                || normalized.contains("+json")
                || normalized.contains("application/xml")
                || normalized.contains("+xml")
                || normalized.contains("application/x-www-form-urlencoded");
    }

    private void clearCapture() {
        captured.reset();
        digest.reset();
        totalBytes = 0;
        truncated = false;
    }
}
