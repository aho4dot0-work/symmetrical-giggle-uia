import '../../../core/design/avatar_tone.dart';

class Person {
  const Person({
    required this.id,
    required this.name,
    required this.initials,
    required this.role,
    required this.avatarTone,
    this.isOnline = false,
    this.mutualConnections = 0,
  });

  final String id;
  final String name;
  final String initials;
  final String role;
  final AvatarTone avatarTone;
  final bool isOnline;
  final int mutualConnections;
}
