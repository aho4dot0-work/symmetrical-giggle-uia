enum AppSection {
  messages,
  workspaces,
  people;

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
