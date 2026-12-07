# Graph Report - My1Application  (2026-12-07)

## Corpus Check
- 144 files · ~62,747 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 132 file(s) not represented in the graph (top: .xml 106, .mdc 8, (none) 4)

## Summary
- 1797 nodes · 4105 edges · 174 communities (27 shown, 147 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 46 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `9e8f6997`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuthRepository
- ContentListFragment.kt
- JapaHostFragment
- AdminContentRepository
- AdminJapaTrackerWhatsAppFragment.kt
- BaseActivity
- MessageDialog.kt
- PermissionHelper.kt
- HomeBannerDialog.java
- JapaSession
- SettingsViewModel
- VideoPlayerFragment
- HomeConfigRepository
- ParticipantJapaListFragment.kt
- HomeFragment
- Japa
- NotificationInboxRepository
- HSVJMainActivity
- JapaDashboardFragment.kt
- UserRole
- AdminSimpleFragments.kt
- dispatchers
- MainActivity.kt
- MainJapaTrackerActivity.kt
- JapaDatabase
- SharedPref
- PopupBannerStore
- AdminInboxFragment.kt
- ViewHolder
- UsersAdapter
- FeedRepository.kt
- ParticipantJapaEntity
- .logException
- LinearLayout
- JapaViewModel
- HSVJApplication
- AlertDialog
- AdminListFragment.kt
- BroadcastNotificationWatcher.kt
- .syncToRealtimeDb
- AdminPushFragment.kt
- SideMenuItem
- r
- HomeBannerItem
- JapaDao
- ForceStartJapaSubmitDialog.kt
- AdminUsersFragment.kt
- StartJapaPhoneDialog.kt
- RecyclerView
- .getInstance
- JapaRepository
- PushInboxFragment.kt
- AdminHubFragment.kt
- HeaderTypes
- LoginActivity.kt
- DeeplinkHandler.kt
- HistoryViewModel
- HomeMenuAdapter
- CompletedJapaDialogFragment.kt
- AddJapaDialogFragment.kt
- .showMessageDialog
- LanguageManager
- JapaDashboardMetrics.kt
- AuthUiMessages.kt
- LanguageAdapter
- JapaDashboardFragment
- .fromHtml
- SankalpFragment.kt
- SettingsFragment.kt
- ExampleInstrumentedTest.kt
- BaseActivity
- databindingutil
- User
- MoreFragment.kt
- JapaDashboardLeaderboardAdapter
- ExampleUnitTest.kt
- NotificationRenderer.java
- JapaTrackerFirebaseRepository
- toast
- JapaDashboardRepository.kt
- launch
- FeedDetailsFragment.kt
- QuickCountDialogFragment.kt
- FeedsAdapter
- UserIdentity.kt
- WebViewFragment.kt
- PdfReaderFragment.kt
- AppUser
- BaseFragment
- SplashViewModel.kt
- AppFirebaseMessagingService.kt
- DateUtils
- SplashActivity.kt
- Participant
- LanguageSelectionDialogFragment.kt

## God Nodes (most connected - your core abstractions)
1. `ParticipantJapaEntity` - 48 edges
2. `HSVJMainActivity` - 47 edges
3. `Japa` - 45 edges
4. `HomeFragment` - 39 edges
5. `AdminContentRepository` - 39 edges
6. `LogUtils` - 38 edges
7. `BaseFragment` - 37 edges
8. `AuthRepository` - 35 edges
9. `SharedPref` - 33 edges
10. `NotificationInboxRepository` - 30 edges

## Surprising Connections (you probably didn't know these)
- `ParticipantJapaListFragment` --calls--> `ParticipantJapaAdapter`  [INFERRED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/ParticipantJapaListFragment.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/ParticipantJapaAdapter.kt
- `JapaDashboardFragment` --calls--> `JapaDashboardLeaderboardAdapter`  [INFERRED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/JapaDashboardFragment.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/JapaDashboardLeaderboardAdapter.kt
- `MainJapaTrackerActivity` --calls--> `JapaTrackerConfigRepository`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/japatracker/MainJapaTrackerActivity.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/data/kotijapa/JapaTrackerConfigRepository.kt
- `AppDatabase` --references--> `ParticipantJapaEntity`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/data/kotijapa/AppDatabase.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/data/kotijapa/ParticipantJapaEntity.kt
- `JapaViewModel` --references--> `ParticipantJapaEntity`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/JapaViewModel.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/data/kotijapa/ParticipantJapaEntity.kt

## Import Cycles
- None detected.

## Communities (174 total, 147 thin omitted)

### Community 2 - "JapaHostFragment"
Cohesion: 0.08
Nodes (4): JapaHostFragment, JapaAdapter, JapaViewHolder, JapaSelectionFragment

### Community 3 - "AdminContentRepository"
Cohesion: 0.06
Nodes (10): AdminContentRepository, TypeToken, TypeToken, TypeToken, TypeToken, PopupBannerRepository, AppUpdateConfig, PopupBannerData (+2 more)

### Community 4 - "AdminJapaTrackerWhatsAppFragment.kt"
Cohesion: 0.19
Nodes (3): JapaTrackerConfigRepository, JapaTrackerWhatsAppConfig, AdminJapaTrackerWhatsAppFragment

### Community 6 - "MessageDialog.kt"
Cohesion: 0.10
Nodes (3): IDialogCallbacks, BaseDialog, MessageDialog

### Community 8 - "HomeBannerDialog.java"
Cohesion: 0.05
Nodes (10): AppUpdateDialog, OnKeyListener, View.OnClickListener, View.OnClickListener, View.OnClickListener, IUpdateCallback, BottomBaseDialog, HomeBannerDialog (+2 more)

### Community 11 - "VideoPlayerFragment"
Cohesion: 0.10
Nodes (3): InstagramReelHelper, VideoPlayerFragment, YouTubePlayerHelper

### Community 12 - "HomeConfigRepository"
Cohesion: 0.14
Nodes (5): HomeConfigRepository, TypeToken, HomeConfig, HomeMenuItem, JapaDashboardPlacement

### Community 15 - "Japa"
Cohesion: 0.12
Nodes (4): Japa, JapaDiffCallback, JapaDiffCallback, JapaSelectionViewModel

### Community 16 - "NotificationInboxRepository"
Cohesion: 0.14
Nodes (5): NotificationInboxRepository, TypeToken, InboxListResponse, InboxMessage, MarkReadResponse

### Community 19 - "UserRole"
Cohesion: 0.12
Nodes (6): rolesAllow(), UserRole, ADMIN, GUEST, SUPERADMIN, USER

### Community 23 - "MainJapaTrackerActivity.kt"
Cohesion: 0.06
Nodes (6): KotiJapaCloudWriteAccess, KotiJapaWeeks, MainJapaTrackerActivity, TextWatcher, TextWatcher, WeekFieldUi

### Community 24 - "JapaDatabase"
Cohesion: 0.11
Nodes (5): DefaultJapa, DatabaseCallback, JapaDatabase, AppDatabase, SankalpViewModel

### Community 28 - "ViewHolder"
Cohesion: 0.10
Nodes (8): VH, VH, HistoryAdapter, HistoryViewHolder, RecordAdapter, ViewHolder, Holder, ParticipantJapaAdapter

### Community 30 - "FeedRepository.kt"
Cohesion: 0.08
Nodes (6): FeedRepository, TypeToken, StaticPageRepository, FeedListResponse, StaticPageContent, ContentDetailsFragment

### Community 31 - "ParticipantJapaEntity"
Cohesion: 0.15
Nodes (3): KotiJapaFirebaseRepository, ParticipantJapaEntity, Diff

### Community 38 - "BroadcastNotificationWatcher.kt"
Cohesion: 0.16
Nodes (3): BroadcastNotificationWatcher, ValueEventListener, ChildEventListener

### Community 44 - "HomeBannerItem"
Cohesion: 0.19
Nodes (3): HomeBannerItem, BannerSliderAdapter, VH

### Community 51 - "JapaRepository"
Cohesion: 0.17
Nodes (3): JapaRepository, SyncResult, UpsertResult

### Community 52 - "PushInboxFragment.kt"
Cohesion: 0.19
Nodes (3): InboxAdapter, PushInboxFragment, VH

### Community 54 - "HeaderTypes"
Cohesion: 0.22
Nodes (8): OnFragmentInteractionListener, HeaderTypes, ALLIMAGES, ARROWTITLE, ONLYIMAGE, ONLYTITLE, REDARROW, TITLECNT

### Community 57 - "HistoryViewModel"
Cohesion: 0.24
Nodes (5): FilterType, ALL, COMPLETED, IN_PROGRESS, HistoryViewModel

### Community 59 - "CompletedJapaDialogFragment.kt"
Cohesion: 0.25
Nodes (5): Action, RESTART, START_NEW, VIEW_HISTORY, CompletedJapaDialogFragment

### Community 64 - "JapaDashboardMetrics.kt"
Cohesion: 0.14
Nodes (4): JapaDashboardMetrics, JapaDashboardUiState, PieSlice, JapaDashboardViewModel

### Community 71 - "SankalpFragment.kt"
Cohesion: 0.06
Nodes (4): HistoryFragment, JapaFragment, SankalpFragment, BaseFragment

### Community 82 - "JapaDashboardLeaderboardAdapter"
Cohesion: 0.30
Nodes (4): LeaderboardRow, Diff, JapaDashboardLeaderboardAdapter, VH

### Community 84 - "NotificationRenderer.java"
Cohesion: 0.10
Nodes (4): NotificationRenderer, CustomTarget<Bitmap>, CustomTarget<Bitmap>, DeepLinking

### Community 164 - "SplashViewModel.kt"
Cohesion: 0.32
Nodes (4): NavigationDestination, LOGIN, MAIN, SplashViewModel

## Knowledge Gaps
- **18 isolated node(s):** `LOGIN`, `MAIN`, `ADMIN`, `GUEST`, `SUPERADMIN` (+13 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 308 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **147 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `LogUtils` connect `HomeBannerDialog.java` to `AuthRepository`, `AdminContentRepository`, `AdminJapaTrackerWhatsAppFragment.kt`, `BaseActivity`, `MessageDialog.kt`, `SettingsViewModel`, `NotificationInboxRepository`, `AdminSimpleFragments.kt`, `dispatchers`, `MainJapaTrackerActivity.kt`, `AdminInboxFragment.kt`, `ViewHolder`, `FeedRepository.kt`, `.logException`, `AppFirebaseMessagingService.kt`, `BroadcastNotificationWatcher.kt`, `.syncToRealtimeDb`, `AdminListFragment.kt`, `AdminPushFragment.kt`, `AdminUsersFragment.kt`, `PushInboxFragment.kt`, `LoginActivity.kt`, `NotificationRenderer.java`, `JapaDashboardRepository.kt`, `launch`?**
  _High betweenness centrality (0.085) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `HomeFragment` (e.g. with `.routeInApp()` and `.onCreate()`) actually correct?**
  _`HomeFragment` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `LOGIN`, `MAIN`, `ADMIN` to the rest of the system?**
  _18 weakly-connected nodes found - possible missing edges._
- **Should `JapaHostFragment` be split into smaller, more focused modules?**
  _Cohesion score 0.08292682926829269 - nodes in this community are weakly interconnected._
- **Why does `Japa` connect `Japa` to `.logException`, `JapaViewModel`, `JapaHostFragment`, `SankalpFragment.kt`, `JapaSession`, `databindingutil`, `User`, `JapaDao`, `launch`, `dispatchers`, `JapaDatabase`, `HistoryViewModel`, `CompletedJapaDialogFragment.kt`, `ViewHolder`, `ParticipantJapaEntity`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Should `AdminContentRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.062310949788263764 - nodes in this community are weakly interconnected._
- **Why does `ParticipantJapaEntity` connect `ParticipantJapaEntity` to `JapaDashboardMetrics.kt`, `Participant`, `JapaDashboardRepository.kt`, `JapaDao`, `ForceStartJapaSubmitDialog.kt`, `launch`, `ParticipantJapaListFragment.kt`, `.getInstance`, `JapaRepository`, `JapaDatabase`, `JapaTrackerFirebaseRepository`, `ViewHolder`?**
  _High betweenness centrality (0.047) - this node is a cross-community bridge._