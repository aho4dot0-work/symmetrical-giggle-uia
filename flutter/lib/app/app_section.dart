enum AppSection {
  messages,
  workspaces,
  people;

  static AppSection fromPreview(String? value) {
    return switch (value) {
      'workspaces' => AppSection.workspaces,
      'people' => AppSection.people,
      _ => AppSection.messages,
    };
  }

  String get label {
    switch (this) {
      case AppSection.messages:
        return 'Tin nhắn';
      case AppSection.workspaces:
        return 'Workspace';
      case AppSection.people:
        return 'Mọi người';
    }
  }
}
