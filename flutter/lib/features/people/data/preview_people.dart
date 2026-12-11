import '../../../core/theme/app_colors.dart';
import '../domain/person.dart';

abstract final class PreviewPeople {
  static const List<Person> all = [
    Person(
      id: 'mai',
      name: 'Mai Anh',
      initials: 'MA',
      role: 'Product designer',
      avatarColor: AppColors.avatarRose,
      isOnline: true,
      mutualConnections: 8,
    ),
    Person(
      id: 'minh',
      name: 'Minh Nguyễn',
      initials: 'MN',
      role: 'Backend engineer',
      avatarColor: AppColors.avatarBlue,
      isOnline: true,
      mutualConnections: 5,
    ),
    Person(
      id: 'huy',
      name: 'Huy Lê',
      initials: 'HL',
      role: 'Product manager',
      avatarColor: AppColors.avatarSage,
      mutualConnections: 4,
    ),
    Person(
      id: 'thao',
      name: 'Thảo Nguyễn',
      initials: 'TN',
      role: 'UX researcher',
      avatarColor: AppColors.avatarLilac,
      isOnline: true,
      mutualConnections: 3,
    ),
    Person(
      id: 'linh',
      name: 'Linh Phạm',
      initials: 'LP',
      role: 'Mobile engineer',
      avatarColor: AppColors.avatarSand,
      mutualConnections: 2,
    ),
  ];
}
