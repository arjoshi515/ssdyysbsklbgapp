# Graph Report - My1Application  (2026-12-06)

## Corpus Check
- 141 files · ~62,019 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 131 file(s) not represented in the graph (top: .xml 105, .mdc 8, (none) 4)

## Summary
- 1772 nodes · 4034 edges · 177 communities (28 shown, 149 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 45 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e802fa1a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuthRepository
- ContentListFragment.kt
- JapaHostFragment
- AdminContentRepository
- JapaFragment
- BaseActivity
- MessageDialog.kt
- AdminForceUpdateFragment.kt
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
- HomeConfigModels.kt
- dispatchers
- MainActivity.kt
- MainJapaTrackerActivity.kt
- JapaDatabase
- SharedPref
- JapaDao
- AdminInboxFragment.kt
- ViewHolder
- LogUtils.kt
- FeedRepository.kt
- ParticipantJapaEntity
- .logException
- .onCreateView
- JapaViewModel
- HSVJApplication
- launch
- AdminListFragment.kt
- BroadcastNotificationWatcher.kt
- .syncToRealtimeDb
- AdminPushFragment.kt
- RecyclerView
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
- Record
- LanguageManager
- JapaDashboardMetrics.kt
- AuthUiMessages.kt
- LanguageAdapter
- JapaDashboardFragment
- SankalpViewModel.kt
- SankalpFragment.kt
- SettingsFragment.kt
- ExampleInstrumentedTest.kt
- BaseActivity
- r
- User
- KotiJapaFirebaseRepository
- MoreFragment.kt
- JapaDashboardLeaderboardAdapter
- ExampleUnitTest.kt
- NotificationRenderer.java
- LayoutInflater
- toast
- JapaDashboardRepository.kt
- JapaDashboardViewModel.kt
- HistoryAdapter
- FeedDetailsFragment.kt
- QuickCountDialogFragment.kt
- FeedsAdapter
- UserIdentity.kt
- .onCreate
- WebViewFragment.kt
- .onCreateView
- PdfReaderFragment.kt
- AppUser
- BaseFragment
- SplashViewModel.kt
- LogUtils
- DateUtils
- SplashActivity.kt
- Participant
- LanguageSelectionDialogFragment.kt

## God Nodes (most connected - your core abstractions)
1. `HSVJMainActivity` - 48 edges
2. `Japa` - 45 edges
3. `ParticipantJapaEntity` - 45 edges
4. `HomeFragment` - 39 edges
5. `AdminContentRepository` - 39 edges
6. `BaseFragment` - 37 edges
7. `AuthRepository` - 36 edges
8. `SharedPref` - 33 edges
9. `LogUtils` - 33 edges
10. `NotificationInboxRepository` - 30 edges

## Surprising Connections (you probably didn't know these)
- `JapaDashboardFragment` --calls--> `JapaDashboardLeaderboardAdapter`  [INFERRED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/JapaDashboardFragment.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/JapaDashboardLeaderboardAdapter.kt
- `ParticipantJapaListFragment` --calls--> `ParticipantJapaAdapter`  [INFERRED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/ParticipantJapaListFragment.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/ParticipantJapaAdapter.kt
- `JapaDashboardViewModel` --references--> `JapaDashboardRepository`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/JapaDashboardViewModel.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/data/kotijapa/dashboard/JapaDashboardRepository.kt
- `HSVJMainActivity` --references--> `AuthRepository`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/HSVJMainActivity.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/data/firebase/AuthRepository.kt
- `AdminUsersFragment` --references--> `AuthRepository`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/admin/AdminUsersFragment.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/data/firebase/AuthRepository.kt

## Import Cycles
- None detected.

## Communities (177 total, 149 thin omitted)

### Community 3 - "AdminContentRepository"
Cohesion: 0.13
Nodes (6): AdminContentRepository, TypeToken, TypeToken, TypeToken, TypeToken, FeedItem

### Community 6 - "MessageDialog.kt"
Cohesion: 0.07
Nodes (4): IDialogCallbacks, BaseDialog, MessageDialog, IDialogCallbacks

### Community 8 - "HomeBannerDialog.java"
Cohesion: 0.05
Nodes (10): PopupBannerStore, AppUpdateDialog, OnKeyListener, View.OnClickListener, View.OnClickListener, View.OnClickListener, IUpdateCallback, BottomBaseDialog (+2 more)

### Community 11 - "VideoPlayerFragment"
Cohesion: 0.10
Nodes (3): InstagramReelHelper, VideoPlayerFragment, YouTubePlayerHelper

### Community 12 - "HomeConfigRepository"
Cohesion: 0.15
Nodes (4): HomeConfigRepository, TypeToken, HomeConfig, JapaDashboardPlacement

### Community 15 - "Japa"
Cohesion: 0.21
Nodes (3): Japa, JapaDiffCallback, JapaDiffCallback

### Community 16 - "NotificationInboxRepository"
Cohesion: 0.15
Nodes (5): NotificationInboxRepository, TypeToken, InboxListResponse, InboxMessage, MarkReadResponse

### Community 19 - "UserRole"
Cohesion: 0.12
Nodes (6): rolesAllow(), UserRole, ADMIN, GUEST, SUPERADMIN, USER

### Community 20 - "HomeConfigModels.kt"
Cohesion: 0.26
Nodes (3): PopupBannerRepository, PopupBannerData, PopupBannerResponse

### Community 23 - "MainJapaTrackerActivity.kt"
Cohesion: 0.07
Nodes (6): KotiJapaCloudWriteAccess, KotiJapaWeeks, MainJapaTrackerActivity, TextWatcher, TextWatcher, WeekFieldUi

### Community 24 - "JapaDatabase"
Cohesion: 0.17
Nodes (4): DefaultJapa, DatabaseCallback, JapaDatabase, AppDatabase

### Community 28 - "ViewHolder"
Cohesion: 0.22
Nodes (4): VH, VH, RecordAdapter, ViewHolder

### Community 30 - "FeedRepository.kt"
Cohesion: 0.08
Nodes (6): FeedRepository, TypeToken, StaticPageRepository, FeedListResponse, StaticPageContent, ContentDetailsFragment

### Community 33 - ".onCreateView"
Cohesion: 0.19
Nodes (3): AdminHeroFragment, AdminPopupFragment, AdminSuggestFields

### Community 38 - "BroadcastNotificationWatcher.kt"
Cohesion: 0.21
Nodes (3): BroadcastNotificationWatcher, ValueEventListener, ChildEventListener

### Community 44 - "HomeBannerItem"
Cohesion: 0.21
Nodes (3): HomeBannerItem, BannerSliderAdapter, VH

### Community 47 - "AdminUsersFragment.kt"
Cohesion: 0.15
Nodes (3): AdminUsersFragment, UsersAdapter, VH

### Community 51 - "JapaRepository"
Cohesion: 0.21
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

### Community 58 - "HomeMenuAdapter"
Cohesion: 0.20
Nodes (3): HomeMenuItem, HomeMenuAdapter, VH

### Community 59 - "CompletedJapaDialogFragment.kt"
Cohesion: 0.25
Nodes (5): Action, RESTART, START_NEW, VIEW_HISTORY, CompletedJapaDialogFragment

### Community 64 - "JapaDashboardMetrics.kt"
Cohesion: 0.20
Nodes (4): JapaDashboardMetrics, JapaDashboardUiState, PieSlice, JapaDashboardViewModel

### Community 71 - "SankalpFragment.kt"
Cohesion: 0.07
Nodes (4): HistoryFragment, JapaSelectionFragment, SankalpFragment, BaseFragment

### Community 82 - "JapaDashboardLeaderboardAdapter"
Cohesion: 0.24
Nodes (4): LeaderboardRow, Diff, JapaDashboardLeaderboardAdapter, VH

### Community 84 - "NotificationRenderer.java"
Cohesion: 0.07
Nodes (6): NotificationRenderer, CustomTarget<Bitmap>, CustomTarget<Bitmap>, DeepLinking, PermissionHelper, Utils

### Community 164 - "SplashViewModel.kt"
Cohesion: 0.32
Nodes (4): NavigationDestination, LOGIN, MAIN, SplashViewModel

## Knowledge Gaps
- **18 isolated node(s):** `ADMIN`, `GUEST`, `SUPERADMIN`, `USER`, `LOGIN` (+13 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 306 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **149 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `LogUtils` connect `LogUtils` to `AuthRepository`, `AdminContentRepository`, `BaseActivity`, `MessageDialog.kt`, `AdminForceUpdateFragment.kt`, `HomeBannerDialog.java`, `SettingsViewModel`, `NotificationInboxRepository`, `HomeConfigModels.kt`, `AdminInboxFragment.kt`, `LogUtils.kt`, `FeedRepository.kt`, `.logException`, `.onCreateView`, `JapaViewModel`, `AdminListFragment.kt`, `BroadcastNotificationWatcher.kt`, `.syncToRealtimeDb`, `AdminPushFragment.kt`, `AdminUsersFragment.kt`, `PushInboxFragment.kt`, `LoginActivity.kt`, `NotificationRenderer.java`?**
  _High betweenness centrality (0.072) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `HomeFragment` (e.g. with `.routeInApp()` and `.onCreate()`) actually correct?**
  _`HomeFragment` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `ADMIN`, `GUEST`, `SUPERADMIN` to the rest of the system?**
  _18 weakly-connected nodes found - possible missing edges._
- **Should `AdminContentRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.13054187192118227 - nodes in this community are weakly interconnected._
- **Why does `Japa` connect `Japa` to `.logException`, `JapaViewModel`, `launch`, `LogUtils`, `SankalpViewModel.kt`, `SankalpFragment.kt`, `JapaSession`, `RecyclerView`, `r`, `JapaDao`, `User`, `HistoryAdapter`, `JapaDatabase`, `HistoryViewModel`, `CompletedJapaDialogFragment.kt`, `ParticipantJapaEntity`?**
  _High betweenness centrality (0.057) - this node is a cross-community bridge._
- **Should `BaseActivity` be split into smaller, more focused modules?**
  _Cohesion score 0.0907258064516129 - nodes in this community are weakly interconnected._
- **Why does `ParticipantJapaEntity` connect `ParticipantJapaEntity` to `JapaDashboardMetrics.kt`, `Flow`, `JapaDashboardViewModel.kt`, `ParticipantJapaListFragment.kt`, `KotiJapaFirebaseRepository`, `JapaRepository`, `dispatchers`, `JapaDatabase`, `JapaDao`, `LayoutInflater`, `Record`?**
  _High betweenness centrality (0.044) - this node is a cross-community bridge._