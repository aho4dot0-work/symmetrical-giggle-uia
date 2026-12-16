import 'package:material_ui/material_ui.dart';

Route<T> adaptivePageRoute<T>(BuildContext context, WidgetBuilder builder) {
  if (MediaQuery.disableAnimationsOf(context)) {
    return PageRouteBuilder<T>(
      pageBuilder: (context, animation, secondaryAnimation) => builder(context),
      transitionDuration: Duration.zero,
      reverseTransitionDuration: Duration.zero,
    );
  }

  return MaterialPageRoute<T>(builder: builder);
}
