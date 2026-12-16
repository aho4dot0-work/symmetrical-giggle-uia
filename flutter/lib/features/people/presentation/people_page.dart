import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../../../core/theme/app_breakpoints.dart';
import '../../../core/theme/app_colors.dart';
import '../../../core/theme/app_spacing.dart';
import '../../../core/widgets/app_avatar.dart';
import '../../../core/widgets/page_heading.dart';
import '../data/preview_people.dart';
import '../domain/person.dart';
import 'person_profile_panel.dart';

class PeoplePage extends StatefulWidget {
  const PeoplePage({super.key, this.initialPersonId});

  final String? initialPersonId;

  @override
  State<PeoplePage> createState() => _PeoplePageState();
}

class _PeoplePageState extends State<PeoplePage> {
  final TextEditingController _searchController = TextEditingController();
  String _query = '';

  @override
  void initState() {
    super.initState();
    final initialPersonId = widget.initialPersonId;
    if (initialPersonId != null) {
      WidgetsBinding.instance.addPostFrameCallback((_) {
        if (!mounted) {
          return;
        }
        final person = PreviewPeople.all.where(
          (candidate) => candidate.id == initialPersonId,
        );
        if (person.isNotEmpty) {
          _openProfile(person.first);
        }
      });
    }
  }

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  List<Person> get _filteredPeople {
    final query = _query.trim().toLowerCase();
    if (query.isEmpty) {
      return PreviewPeople.all;
    }

    return PreviewPeople.all.where((person) {
      return ('${person.name} ${person.role}').toLowerCase().contains(query);
    }).toList();
  }

  void _openProfile(Person person) {
    final isCompact = MediaQuery.sizeOf(context).width < AppBreakpoints.compact;
    if (isCompact) {
      unawaited(
        showModalBottomSheet<void>(
          context: context,
          isScrollControlled: true,
          useSafeArea: true,
          backgroundColor: AppColors.surface,
          shape: const RoundedRectangleBorder(
            borderRadius: BorderRadius.vertical(top: Radius.circular(18)),
          ),
          builder: (_) => PersonProfilePanel(person: person),
        ),
      );
      return;
    }

    unawaited(
      showDialog<void>(
        context: context,
        builder: (_) => Dialog(
          backgroundColor: AppColors.surface,
          surfaceTintColor: Colors.transparent,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(16),
          ),
          child: PersonProfilePanel(person: person),
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return FocusTraversalGroup(
      child: Column(
        children: [
          const PageHeading(
            title: 'Mọi người',
            description: 'Những người bạn có thể kết nối',
          ),
          FocusTraversalOrder(
            order: const NumericFocusOrder(0),
            child: Padding(
              padding: const EdgeInsets.fromLTRB(28, 0, 28, 20),
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 560),
                child: MergeSemantics(
                  child: Semantics(
                    label: 'Tìm theo tên hoặc vai trò',
                    textField: true,
                    child: TextField(
                      controller: _searchController,
                      onChanged: (value) => setState(() => _query = value),
                      decoration: const InputDecoration(
                        hintText: 'Nhập tên hoặc vai trò',
                        prefixIcon: Icon(Icons.search, size: 19),
                      ),
                    ),
                  ),
                ),
              ),
            ),
          ),
          Expanded(
            child: Align(
              alignment: Alignment.topCenter,
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 760),
                child: _filteredPeople.isEmpty
                    ? Center(
                        child: Text(
                          'Không tìm thấy thành viên phù hợp',
                          style: Theme.of(context).textTheme.bodyMedium,
                        ),
                      )
                    : ListView.separated(
                        padding: const EdgeInsets.fromLTRB(28, 0, 28, 28),
                        itemCount: _filteredPeople.length,
                        separatorBuilder: (context, index) =>
                            const SizedBox(height: AppSpacing.xs),
                        itemBuilder: (context, index) {
                          final person = _filteredPeople[index];
                          return FocusTraversalOrder(
                            order: NumericFocusOrder(index + 1),
                            child: _PersonRow(
                              person: person,
                              onTap: () => _openProfile(person),
                            ),
                          );
                        },
                      ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _PersonRow extends StatelessWidget {
  const _PersonRow({required this.person, required this.onTap});

  final Person person;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final avatar = AppAvatar(
      initials: person.initials,
      color: AppColors.avatar(person.avatarTone),
      isOnline: person.isOnline,
      size: 44,
    );
    final details = Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(person.name, style: Theme.of(context).textTheme.titleMedium),
        const SizedBox(height: 4),
        Text(person.role, style: Theme.of(context).textTheme.bodySmall),
        if (person.mutualConnections > 0) ...[
          const SizedBox(height: 3),
          Text(
            '${person.mutualConnections} bạn chung',
            style: Theme.of(context).textTheme.bodySmall,
          ),
        ],
      ],
    );
    const status = Text(
      'Đang hoạt động',
      style: TextStyle(color: AppColors.positive, fontSize: 11),
    );
    final semanticLabel = [
      'Mở hồ sơ của ${person.name}',
      person.role,
      if (person.mutualConnections > 0) '${person.mutualConnections} bạn chung',
      if (person.isOnline) 'Đang hoạt động',
    ].join(', ');

    return MergeSemantics(
      child: Semantics(
        label: semanticLabel,
        button: true,
        child: Material(
          color: AppColors.surface,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(12),
            side: const BorderSide(color: AppColors.line),
          ),
          child: InkWell(
            onTap: onTap,
            borderRadius: BorderRadius.circular(12),
            child: ExcludeSemantics(
              child: Padding(
                padding: const EdgeInsets.symmetric(
                  horizontal: AppSpacing.md,
                  vertical: AppSpacing.sm,
                ),
                child: LayoutBuilder(
                  builder: (context, constraints) {
                    final textScale = MediaQuery.textScalerOf(context).scale(1);
                    final useStackedLayout =
                        constraints.maxWidth < 260 || textScale > 1.3;

                    if (useStackedLayout) {
                      return Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Row(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              avatar,
                              const SizedBox(width: AppSpacing.md),
                              Expanded(child: details),
                            ],
                          ),
                          if (person.isOnline)
                            const Padding(
                              padding: EdgeInsets.only(left: 60),
                              child: status,
                            ),
                        ],
                      );
                    }

                    return Row(
                      children: [
                        avatar,
                        const SizedBox(width: AppSpacing.md),
                        Expanded(child: details),
                        if (person.isOnline) status,
                      ],
                    );
                  },
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}
