import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../core/theme/app_breakpoints.dart';
import '../core/theme/app_colors.dart';
import '../core/theme/app_spacing.dart';
import '../core/widgets/app_avatar.dart';
import '../features/inbox/application/inbox_controller.dart';
import '../features/inbox/data/preview_inbox_repository.dart';
import '../features/inbox/domain/inbox_repository.dart';
import '../features/inbox/presentation/inbox_page.dart';
import '../features/people/presentation/people_page.dart';
import '../features/workspaces/presentation/workspaces_page.dart';
import 'app_section.dart';

class AppShell extends StatefulWidget {
  const AppShell({
    super.key,
    this.initialSection = AppSection.messages,
    this.initialPersonId,
    this.onSignOut,
    this.inboxRepository,
    this.showPreviewNotice = true,
  });

  final AppSection initialSection;
  final String? initialPersonId;
  final VoidCallback? onSignOut;
  final InboxRepository? inboxRepository;
  final bool showPreviewNotice;

  @override
  State<AppShell> createState() => _AppShellState();
}

class _AppShellState extends State<AppShell> {
  late final InboxController _inboxController;
  late AppSection _section;

  @override
  void initState() {
    super.initState();
    _section = widget.initialSection;
    _inboxController = InboxController(
      repository: widget.inboxRepository ?? PreviewInboxRepository(),
    );
    unawaited(_inboxController.load());
  }

  @override
  void dispose() {
    _inboxController.dispose();
    super.dispose();
  }

  void _selectSection(int index) {
    setState(() {
      _section = AppSection.values[index];
    });
  }

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final isCompact = constraints.maxWidth < AppBreakpoints.compact;
        final textScale = MediaQuery.textScalerOf(context).scale(1);
        final navigationBarHeight = 80 + (textScale - 1) * 24;
        return Scaffold(
          backgroundColor: AppColors.canvas,
          body: SafeArea(
            child: Row(
              children: [
                if (!isCompact)
                  _AppNavigationRail(
                    selectedSection: _section,
                    onSelected: _selectSection,
                    onSignOut: widget.onSignOut,
                  ),
                Expanded(
                  child: IndexedStack(
                    index: AppSection.values.indexOf(_section),
                    children: [
                      ExcludeFocus(
                        excluding: _section != AppSection.messages,
                        child: InboxPage(
                          controller: _inboxController,
                          showPreviewNotice: widget.showPreviewNotice,
                        ),
                      ),
                      ExcludeFocus(
                        excluding: _section != AppSection.workspaces,
                        child: const WorkspacesPage(),
                      ),
                      ExcludeFocus(
                        excluding: _section != AppSection.people,
                        child: PeoplePage(
                          initialPersonId: widget.initialPersonId,
                        ),
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
          bottomNavigationBar: isCompact
              ? Row(
                  children: [
                    Expanded(
                      child: NavigationBar(
                        height: navigationBarHeight,
                        animationDuration:
                            MediaQuery.disableAnimationsOf(context)
                            ? Duration.zero
                            : null,
                        selectedIndex: AppSection.values.indexOf(_section),
                        onDestinationSelected: _selectSection,
                        destinations: const [
                          NavigationDestination(
                            icon: Icon(Icons.chat_bubble_outline),
                            selectedIcon: Icon(Icons.chat_bubble),
                            label: 'Tin nhắn',
                          ),
                          NavigationDestination(
                            icon: Icon(Icons.workspaces_outline),
                            selectedIcon: Icon(Icons.workspaces),
                            label: 'Workspace',
                          ),
                          NavigationDestination(
                            icon: Icon(Icons.people_outline),
                            selectedIcon: Icon(Icons.people),
                            label: 'Mọi người',
                          ),
                        ],
                      ),
                    ),
                    if (widget.onSignOut != null)
                      Padding(
                        padding: const EdgeInsets.only(right: AppSpacing.xs),
                        child: IconButton(
                          tooltip: 'Đăng xuất',
                          onPressed: widget.onSignOut,
                          icon: const Icon(Icons.logout_outlined),
                        ),
                      ),
                  ],
                )
              : null,
        );
      },
    );
  }
}

class _AppNavigationRail extends StatelessWidget {
  const _AppNavigationRail({
    required this.selectedSection,
    required this.onSelected,
    this.onSignOut,
  });

  final AppSection selectedSection;
  final ValueChanged<int> onSelected;
  final VoidCallback? onSignOut;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 76,
      color: AppColors.rail,
      child: Column(
        children: [
          const SizedBox(height: AppSpacing.md),
          const _BrandMark(),
          const SizedBox(height: AppSpacing.xxl),
          Expanded(
            child: NavigationRail(
              backgroundColor: AppColors.rail,
              selectedIndex: AppSection.values.indexOf(selectedSection),
              onDestinationSelected: onSelected,
              labelType: NavigationRailLabelType.none,
              minWidth: 76,
              indicatorColor: AppColors.railSelected,
              selectedIconTheme: const IconThemeData(
                color: Colors.white,
                size: 21,
              ),
              unselectedIconTheme: const IconThemeData(
                color: Color(0xFFB9BAB1),
                size: 21,
              ),
              destinations: const [
                NavigationRailDestination(
                  icon: Icon(Icons.chat_bubble_outline),
                  selectedIcon: Icon(Icons.chat_bubble),
                  label: Text('Tin nhắn'),
                ),
                NavigationRailDestination(
                  icon: Icon(Icons.workspaces_outline),
                  selectedIcon: Icon(Icons.workspaces),
                  label: Text('Workspace'),
                ),
                NavigationRailDestination(
                  icon: Icon(Icons.people_outline),
                  selectedIcon: Icon(Icons.people),
                  label: Text('Mọi người'),
                ),
              ],
            ),
          ),
          if (onSignOut != null)
            Padding(
              padding: const EdgeInsets.only(bottom: AppSpacing.xs),
              child: IconButton(
                tooltip: 'Đăng xuất',
                color: const Color(0xFFB9BAB1),
                onPressed: onSignOut,
                icon: const Icon(Icons.logout_outlined),
              ),
            ),
          const Padding(
            padding: EdgeInsets.only(bottom: AppSpacing.md),
            child: AppAvatar(
              initials: 'JD',
              color: Color(0xFFD9D0C2),
              size: 38,
            ),
          ),
        ],
      ),
    );
  }
}

class _BrandMark extends StatelessWidget {
  const _BrandMark();

  @override
  Widget build(BuildContext context) {
    return const Tooltip(
      message: 'rango-udi',
      child: DecoratedBox(
        decoration: BoxDecoration(
          color: AppColors.accent,
          borderRadius: BorderRadius.all(Radius.circular(10)),
        ),
        child: SizedBox(
          width: 36,
          height: 36,
          child: Center(
            child: Icon(Icons.forum_outlined, color: Colors.white, size: 20),
          ),
        ),
      ),
    );
  }
}
