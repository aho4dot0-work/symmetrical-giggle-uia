import '../../../core/design/avatar_tone.dart';
import '../domain/person.dart';

abstract final class PreviewPeople {
  static const List<Person> all = [
    Person(
      id: 'mai',
      name: 'Mai Anh',
      initials: 'MA',
      role: 'Product designer',
      avatarTone: AvatarTone.rose,
      isOnline: true,
      mutualConnections: 8,
    ),
    Person(
      id: 'minh',
      name: 'Minh Nguyễn',
      initials: 'MN',
      role: 'Backend engineer',
      avatarTone: AvatarTone.blue,
      isOnline: true,
      mutualConnections: 5,
    ),
    Person(
      id: 'huy',
      name: 'Huy Lê',
      initials: 'HL',
      role: 'Product manager',
      avatarTone: AvatarTone.sage,
      mutualConnections: 4,
    ),
    Person(
      id: 'thao',
      name: 'Thảo Nguyễn',
      initials: 'TN',
      role: 'UX researcher',
      avatarTone: AvatarTone.lilac,
      isOnline: true,
      mutualConnections: 3,
    ),
    Person(
      id: 'linh',
      name: 'Linh Phạm',
      initials: 'LP',
      role: 'Mobile engineer',
      avatarTone: AvatarTone.sand,
      mutualConnections: 2,
    ),
  ];
}
