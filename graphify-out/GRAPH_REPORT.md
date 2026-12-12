# Graph Report - ssdyysbsklbgapp  (2026-12-12)

## Corpus Check
- 144 files · ~63,466 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 132 file(s) not represented in the graph (top: .xml 106, .mdc 8, (none) 4)
- WARNING: 132 of 320 files seen (41%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1813 nodes · 4107 edges · 185 communities (25 shown, 160 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 47 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `58e4788a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuthRepository
- StartJapaPhoneDialog.kt
- JapaHostFragment
- AdminContentRepository
- AdminJapaTrackerWhatsAppFragment.kt
- BaseActivity
- MessageDialog.kt
- PermissionHelper.kt
- AppUpdateDialog
- JapaFragment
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
- BottomBaseDialog.java
- LogUtils
- MainActivity.kt
- MainJapaTrackerActivity
- JapaDatabase
- SharedPref
- HomeBannerDialog.java
- AdminInboxFragment.kt
- LanguageManager
- UsersAdapter
- ContentListFragment.kt
- ParticipantJapaEntity
- .logException
- AdminSimpleFragments.kt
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
- RecyclerView
- Record
- JapaRepository
- PushInboxFragment.kt
- AdminHubFragment.kt
- HeaderTypes
- LoginActivity.kt
- DeeplinkHandler.kt
- HistoryViewModel
- HomeMenuAdapter
- JapaDao
- AddJapaDialogFragment.kt
- .showMessageDialog
- BaseDialog.kt
- JapaDashboardMetrics.kt
- launch
- SankalpFragment.kt
- JapaDashboardFragment
- SankalpViewModel.kt
- HistoryFragment.kt
- SettingsFragment.kt
- ExampleInstrumentedTest.kt
- BaseActivity
- ContentDetailsFragment.kt
- .getInstance
- ListOnlyRecordAdapter
- MoreFragment.kt
- JapaDashboardLeaderboardAdapter
- ExampleUnitTest.kt
- NotificationRenderer.java
- ViewHolder
- toast
- AppUser
- kotijapa/JapaViewModel.kt
- HistoryAdapter
- JapaDashboardViewModel.kt
- QuickCountDialogFragment.kt
- FeedsAdapter
- TextWatcher
- .submit
- BaseFragment
- PopupBannerStore
- JapaTrackerWhatsAppConfig
- KotiJapaWeeks
- KotiJapaFirebaseRepository
- ParticipantJapaAdapter
- Constants
- SplashViewModel.kt
- AppFirebaseMessagingService.kt
- DateUtils
- SplashActivity.kt
- LanguageSelectionDialogFragment.kt
- AddRemarksDialogFragment.kt
- BaseFragment
- AuthUiMessages.kt
- User
- .setupAdapters
- JapaTrackerFirebaseRepository

## God Nodes (most connected - your core abstractions)
1. `HSVJMainActivity` - 47 edges
2. `Japa` - 45 edges
3. `ParticipantJapaEntity` - 45 edges
4. `HomeFragment` - 39 edges
5. `AdminContentRepository` - 39 edges
6. `BaseFragment` - 37 edges
7. `AuthRepository` - 34 edges
8. `LogUtils` - 34 edges
9. `SharedPref` - 33 edges
10. `MainJapaTrackerActivity` - 30 edges

## Surprising Connections (you probably didn't know these)
- `ParticipantJapaListFragment` --calls--> `ParticipantJapaAdapter`  [INFERRED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/ParticipantJapaListFragment.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/ParticipantJapaAdapter.kt
- `VH` --inherits--> `ViewHolder`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/admin/AdminInboxFragment.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/japatracker/RecordAdapter.kt
- `JapaDashboardFragment` --calls--> `JapaDashboardLeaderboardAdapter`  [INFERRED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/JapaDashboardFragment.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/JapaDashboardLeaderboardAdapter.kt
- `MainJapaTrackerActivity` --calls--> `JapaTrackerConfigRepository`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/japatracker/MainJapaTrackerActivity.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/data/kotijapa/JapaTrackerConfigRepository.kt
- `MainJapaTrackerActivity` --references--> `RecordAdapter`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/japatracker/MainJapaTrackerActivity.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/japatracker/RecordAdapter.kt

## Import Cycles
- None detected.

## Communities (185 total, 160 thin omitted)

### Community 2 - "JapaHostFragment"
Cohesion: 0.06
Nodes (9): JapaHostFragment, JapaAdapter, JapaViewHolder, Action, RESTART, START_NEW, VIEW_HISTORY, CompletedJapaDialogFragment (+1 more)

### Community 3 - "AdminContentRepository"
Cohesion: 0.05
Nodes (12): AdminContentRepository, TypeToken, TypeToken, TypeToken, TypeToken, PopupBannerRepository, AppUpdateConfig, FeedItem (+4 more)

### Community 8 - "AppUpdateDialog"
Cohesion: 0.13
Nodes (6): AppUpdateDialog, OnKeyListener, View.OnClickListener, View.OnClickListener, View.OnClickListener, IUpdateCallback

### Community 11 - "VideoPlayerFragment"
Cohesion: 0.10
Nodes (3): InstagramReelHelper, VideoPlayerFragment, YouTubePlayerHelper

### Community 12 - "HomeConfigRepository"
Cohesion: 0.07
Nodes (8): HomeConfigRepository, TypeToken, JapaDashboardRepository, ValueEventListener, Participant, HomeConfig, HomeMenuItem, JapaDashboardPlacement

### Community 15 - "Japa"
Cohesion: 0.13
Nodes (4): Japa, JapaDiffCallback, JapaDiffCallback, JapaSelectionViewModel

### Community 16 - "NotificationInboxRepository"
Cohesion: 0.15
Nodes (5): NotificationInboxRepository, TypeToken, InboxListResponse, InboxMessage, MarkReadResponse

### Community 19 - "UserRole"
Cohesion: 0.13
Nodes (6): rolesAllow(), UserRole, ADMIN, GUEST, SUPERADMIN, USER

### Community 24 - "JapaDatabase"
Cohesion: 0.15
Nodes (4): DefaultJapa, DatabaseCallback, JapaDatabase, AppDatabase

### Community 28 - "LanguageManager"
Cohesion: 0.14
Nodes (4): LanguageAdapter, LanguageViewHolder, Language, LanguageManager

### Community 30 - "ContentListFragment.kt"
Cohesion: 0.08
Nodes (6): FeedRepository, TypeToken, StaticPageRepository, FeedListResponse, StaticPageContent, ContentListFragment

### Community 33 - "AdminSimpleFragments.kt"
Cohesion: 0.20
Nodes (3): AdminHeroFragment, AdminPopupFragment, AdminSuggestFields

### Community 38 - "BroadcastNotificationWatcher.kt"
Cohesion: 0.16
Nodes (3): BroadcastNotificationWatcher, ValueEventListener, ChildEventListener

### Community 44 - "HomeBannerItem"
Cohesion: 0.23
Nodes (3): HomeBannerItem, BannerSliderAdapter, VH

### Community 45 - "JapaDao"
Cohesion: 0.10
Nodes (3): JapaDao, AppSettings, JapaSession

### Community 51 - "JapaRepository"
Cohesion: 0.17
Nodes (3): JapaRepository, SyncResult, UpsertResult

### Community 52 - "PushInboxFragment.kt"
Cohesion: 0.19
Nodes (3): InboxAdapter, PushInboxFragment, VH

### Community 54 - "HeaderTypes"
Cohesion: 0.20
Nodes (8): OnFragmentInteractionListener, HeaderTypes, ALLIMAGES, ARROWTITLE, ONLYIMAGE, ONLYTITLE, REDARROW, TITLECNT

### Community 57 - "HistoryViewModel"
Cohesion: 0.24
Nodes (5): FilterType, ALL, COMPLETED, IN_PROGRESS, HistoryViewModel

### Community 64 - "JapaDashboardMetrics.kt"
Cohesion: 0.21
Nodes (4): JapaDashboardMetrics, JapaDashboardUiState, PieSlice, ValueFormatter

### Community 82 - "JapaDashboardLeaderboardAdapter"
Cohesion: 0.29
Nodes (4): LeaderboardRow, JapaDashboardLeaderboardAdapter, Diff, VH

### Community 84 - "NotificationRenderer.java"
Cohesion: 0.08
Nodes (5): NotificationRenderer, CustomTarget<Bitmap>, CustomTarget<Bitmap>, DeepLinking, Utils

### Community 91 - "ViewHolder"
Cohesion: 0.27
Nodes (3): VH, RecordAdapter, ViewHolder

### Community 147 - "BaseFragment"
Cohesion: 0.14
Nodes (3): BaseFragment, PdfReaderFragment, WebViewFragment

### Community 164 - "SplashViewModel.kt"
Cohesion: 0.32
Nodes (4): NavigationDestination, LOGIN, MAIN, SplashViewModel

## Knowledge Gaps
- **18 isolated node(s):** `LOGIN`, `MAIN`, `ADMIN`, `GUEST`, `SUPERADMIN` (+13 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 311 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **160 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `LogUtils` connect `LogUtils` to `AuthRepository`, `AdminContentRepository`, `BaseActivity`, `MessageDialog.kt`, `AppUpdateDialog`, `NotificationInboxRepository`, `HomeBannerDialog.java`, `AdminInboxFragment.kt`, `ContentListFragment.kt`, `.logException`, `AdminSimpleFragments.kt`, `AppFirebaseMessagingService.kt`, `BroadcastNotificationWatcher.kt`, `.syncToRealtimeDb`, `AdminListFragment.kt`, `AdminPushFragment.kt`, `AdminUsersFragment.kt`, `PushInboxFragment.kt`, `LoginActivity.kt`, `BaseDialog.kt`, `launch`, `NotificationRenderer.java`, `ViewHolder`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `HomeFragment` (e.g. with `.routeInApp()` and `.onCreate()`) actually correct?**
  _`HomeFragment` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `LOGIN`, `MAIN`, `ADMIN` to the rest of the system?**
  _18 weakly-connected nodes found - possible missing edges._
- **Should `JapaHostFragment` be split into smaller, more focused modules?**
  _Cohesion score 0.06095791001451379 - nodes in this community are weakly interconnected._
- **Why does `HSVJMainActivity` connect `HSVJMainActivity` to `AuthRepository`, `PermissionHelper.kt`, `SettingsFragment.kt`, `SideMenuItem`, `SplashActivity.kt`, `HomeConfigRepository`, `RecyclerView`, `.onCreate`, `ContentListFragment.kt`, `HeaderTypes`, `LoginActivity.kt`, `SharedPref`, `HSVJMainActivity.kt`, `.showMessageDialog`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._
- **Should `AdminContentRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.05136986301369863 - nodes in this community are weakly interconnected._
- **Why does `Japa` connect `Japa` to `.logException`, `launch`, `JapaViewModel`, `JapaHostFragment`, `SankalpViewModel.kt`, `HistoryFragment.kt`, `JapaDao`, `AddRemarksDialogFragment.kt`, `LogUtils`, `JapaDatabase`, `HistoryViewModel`, `HistoryAdapter`, `ParticipantJapaEntity`?**
  _High betweenness centrality (0.044) - this node is a cross-community bridge._