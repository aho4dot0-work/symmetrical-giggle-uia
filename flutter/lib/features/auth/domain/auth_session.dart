class AuthSession {
  const AuthSession({
    required this.userAccountId,
    required this.primaryEmail,
    required this.displayName,
    required this.sessionId,
    required this.accessToken,
    required this.refreshToken,
    required this.expiresAt,
  });

  final String userAccountId;
  final String primaryEmail;
  final String displayName;
  final String sessionId;
  final String accessToken;
  final String refreshToken;
  final DateTime expiresAt;

  factory AuthSession.fromJson(Map<String, dynamic> json) {
    final expiresIn = (json['expiresIn'] as num?)?.toInt() ?? 900;
    final expiresAtValue = json['expiresAt'] as String?;
    final expiresAt = expiresAtValue == null
        ? DateTime.now().add(Duration(seconds: expiresIn))
        : DateTime.tryParse(expiresAtValue) ??
              DateTime.now().add(Duration(seconds: expiresIn));

    return AuthSession(
      userAccountId: json['userAccountId'] as String,
      primaryEmail: json['primaryEmail'] as String,
      displayName:
          (json['displayName'] as String?) ?? (json['primaryEmail'] as String),
      sessionId: json['sessionId'] as String,
      accessToken: json['accessToken'] as String,
      refreshToken: json['refreshToken'] as String,
      expiresAt: expiresAt,
    );
  }

  Map<String, Object?> toJson() => {
    'userAccountId': userAccountId,
    'primaryEmail': primaryEmail,
    'displayName': displayName,
    'sessionId': sessionId,
    'accessToken': accessToken,
    'refreshToken': refreshToken,
    'expiresAt': expiresAt.toIso8601String(),
  };
}
