# Graph Report - My1Application  (2026-12-27)

## Corpus Check
- 164 files · ~66,792 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 157 file(s) not represented in the graph (top: .xml 129, .mdc 8, (none) 4)

## Summary
- 2055 nodes · 4561 edges · 256 communities (31 shown, 225 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 48 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `13ae9f4a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- ContentListFragment.kt
- BaseActivity
- AdminContentRepository
- NotificationRenderer.java
- JapaSelectionFragment.kt
- PushInboxFragment.kt
- NotificationInboxRepository
- HomeConfigRepository
- LanguageSelectionDialogFragment.kt
- HomeFragment
- VideoPlayerFragment.kt
- JapaDao
- AuthRepository
- HSVJMainActivity
- AdminJapaCategoriesFragment.kt
- JapaDashboardViewModel.kt
- r
- SharedPref
- JapaDashboardRepository.kt
- ForceStartJapaSubmitDialog.kt
- MessageDialog.kt
- HomeBannerDialog.java
- JapaItem
- HistoryViewModel
- JapaViewModel
- JapaDashboardFragment
- AppUpdateDialog
- ParticipantJapaListFragment.kt
- UserRole
- ParticipantJapaEntity
- .logException
- SettingsViewModel
- HSVJApplication
- JapaRepository
- RecyclerView
- AdminInboxFragment.kt
- PdfReaderFragment.kt
- ssdyysbsklbgapp/constants/DefaultJapa.kt
- AdminPushFragment.kt
- AdminUsersFragment.kt
- await
- JapaDatabase
- LoginViewModel.kt
- JapaDashboardLeaderboardAdapter
- JapaDao
- LogUtils
- StartJapaPhoneDialog.kt
- ViewHolder
- lifecyclescope
- AdminListFragment.kt
- SideMenuAdapter
- Utils.kt
- SplashActivity.kt
- MainJapaTrackerActivity
- android.os.Bundle
- .onCreateView
- HomeMenuAdapter
- ListOnlyRecordAdapter
- SettingsFragment.kt
- LanguageManager
- PermissionHelper.kt
- .getInstance
- launch
- JapaDashboardMetrics.kt
- AdminHubFragment.kt
- KotiJapaWeeks
- CompletedJapaDialogFragment.kt
- LanguageAdapter
- MainJapaTrackerActivity.kt
- HeaderTypes
- .showRecordDialog
- AdminForceUpdateFragment.kt
- JapaFlowDataSourceImpl
- BaseActivity
- TextWatcher
- ParticipantJapaAdapter
- AddJapaDialogFragment.kt
- LoginActivity.kt
- JapaSelectionViewModel
- AppDatabase
- PopupBannerStore
- .showMessageDialog
- MoreFragment.kt
- UsersAdapter
- HistoryAdapter
- toast
- AlertDialog
- DeeplinkHandler.kt
- Constants
- SplashViewModel.kt
- DateUtils
- HSVJMainActivity.kt
- ExampleInstrumentedTest.kt
- databindingutil
- JapaCompletionDialogFragment.kt
- .syncToRealtimeDb
- JapaTrackerWhatsAppConfig
- SideMenuItem
- HistoryFragment.kt
- ChildEventListener
- ExampleUnitTest.kt
- JapaModuleRegistry
- VideoPlayerFragment.kt
- AdminJapaDashboardFragment.kt
- User
- AppUser
- PopupBannerRepository.kt
- FeedItem
- launch
- FeedsAdapter
- JapaFragment
- AdminContentRepository.kt
- JapaAdapter
- KotiJapaFirebaseRepository
- JapaItem
- .parseList
- JapaSession
- OnItemSelectedListener

## God Nodes (most connected - your core abstractions)
1. `HSVJMainActivity` - 54 edges
2. `ParticipantJapaEntity` - 49 edges
3. `AdminContentRepository` - 48 edges
4. `JapaItem` - 45 edges
5. `LogUtils` - 43 edges
6. `HomeFragment` - 39 edges
7. `BaseFragment` - 37 edges
8. `AuthRepository` - 36 edges
9. `SharedPref` - 32 edges
10. `UserRole` - 31 edges

## Surprising Connections (you probably didn't know these)
- `JapaFlowDataSourceImpl` --implements--> `JapaFlowDataSource`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/japa/JapaFlowDataSourceImpl.kt → japamodule/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/japa/di/JapaFlowDataSource.kt
- `HSVJMainActivity` --implements--> `JapaShellHost`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/HSVJMainActivity.kt → japamodule/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/japa/di/JapaShellHost.kt
- `JapaDashboardFragment` --calls--> `JapaDashboardLeaderboardAdapter`  [INFERRED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/JapaDashboardFragment.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/JapaDashboardLeaderboardAdapter.kt
- `ParticipantJapaListFragment` --calls--> `ParticipantJapaAdapter`  [INFERRED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/ParticipantJapaListFragment.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/ParticipantJapaAdapter.kt
- `JapaRepository` --references--> `JapaDao`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/data/repository/JapaRepository.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/data/database/JapaDao.kt

## Import Cycles
- None detected.

## Communities (256 total, 225 thin omitted)

### Community 0 - "ContentListFragment.kt"
Cohesion: 0.06
Nodes (7): FeedRepository, TypeToken, StaticPageRepository, FeedListResponse, StaticPageContent, ContentDetailsFragment, ContentListFragment

### Community 2 - "AdminContentRepository"
Cohesion: 0.17
Nodes (3): AdminContentRepository, TypeToken, JapaDashboardPlacement

### Community 3 - "NotificationRenderer.java"
Cohesion: 0.10
Nodes (4): NotificationRenderer, CustomTarget<Bitmap>, CustomTarget<Bitmap>, DeepLinking

### Community 4 - "JapaSelectionFragment.kt"
Cohesion: 0.06
Nodes (6): JapaShellHost, JapaBaseFragment, JapaCategoryFragment, JapaHostFragment, SankalpFragment, JapaSelectionFragment

### Community 5 - "PushInboxFragment.kt"
Cohesion: 0.19
Nodes (3): InboxAdapter, PushInboxFragment, VH

### Community 6 - "NotificationInboxRepository"
Cohesion: 0.12
Nodes (6): NotificationInboxRepository, TypeToken, AppUpdateConfig, InboxListResponse, InboxMessage, MarkReadResponse

### Community 7 - "HomeConfigRepository"
Cohesion: 0.15
Nodes (4): HomeConfigRepository, TypeToken, HomeConfig, HomeMenuItem

### Community 18 - "JapaDashboardRepository.kt"
Cohesion: 0.13
Nodes (3): JapaDashboardRepository, ValueEventListener, Participant

### Community 20 - "MessageDialog.kt"
Cohesion: 0.10
Nodes (3): IDialogCallbacks, BaseDialog, MessageDialog

### Community 22 - "JapaItem"
Cohesion: 0.10
Nodes (3): JapaSessionItem, JapaFlowDataSource, JapaModule

### Community 23 - "HistoryViewModel"
Cohesion: 0.19
Nodes (5): FilterType, ALL, COMPLETED, IN_PROGRESS, HistoryViewModel

### Community 27 - "AppUpdateDialog"
Cohesion: 0.19
Nodes (5): AppUpdateDialog, View.OnClickListener, View.OnClickListener, View.OnClickListener, IUpdateCallback

### Community 29 - "UserRole"
Cohesion: 0.15
Nodes (6): rolesAllow(), UserRole, ADMIN, GUEST, SUPERADMIN, USER

### Community 30 - "ParticipantJapaEntity"
Cohesion: 0.15
Nodes (3): JapaTrackerFirebaseRepository, ParticipantJapaEntity, Diff

### Community 34 - "JapaRepository"
Cohesion: 0.16
Nodes (3): JapaRepository, SyncResult, UpsertResult

### Community 35 - "RecyclerView"
Cohesion: 0.19
Nodes (3): HomeBannerItem, BannerSliderAdapter, VH

### Community 37 - "PdfReaderFragment.kt"
Cohesion: 0.14
Nodes (3): BaseFragment, PdfReaderFragment, WebViewFragment

### Community 46 - "JapaDashboardLeaderboardAdapter"
Cohesion: 0.22
Nodes (4): LeaderboardRow, Diff, JapaDashboardLeaderboardAdapter, VH

### Community 50 - "ViewHolder"
Cohesion: 0.20
Nodes (4): VH, VH, RecordAdapter, ViewHolder

### Community 58 - ".onCreateView"
Cohesion: 0.20
Nodes (3): AdminHeroFragment, AdminPopupFragment, AdminSuggestFields

### Community 65 - "launch"
Cohesion: 0.08
Nodes (13): CategorySource, DEFAULT, FIREBASE, JapaCategory, JapaCategoryRemoteSource, TypeToken, RemoteCategory, RemoteEnvelope (+5 more)

### Community 66 - "JapaDashboardMetrics.kt"
Cohesion: 0.16
Nodes (4): JapaDashboardMetrics, JapaDashboardUiState, PieSlice, JapaDashboardViewModel

### Community 70 - "CompletedJapaDialogFragment.kt"
Cohesion: 0.25
Nodes (5): Action, RESTART, START_NEW, VIEW_HISTORY, CompletedJapaDialogFragment

### Community 73 - "HeaderTypes"
Cohesion: 0.20
Nodes (8): OnFragmentInteractionListener, HeaderTypes, ALLIMAGES, ARROWTITLE, ONLYIMAGE, ONLYTITLE, REDARROW, TITLECNT

### Community 94 - "SplashViewModel.kt"
Cohesion: 0.32
Nodes (4): NavigationDestination, LOGIN, MAIN, SplashViewModel

### Community 96 - "HSVJMainActivity.kt"
Cohesion: 0.20
Nodes (3): JapaCategoryIds, JapaDeeplinkRouter, StartJapaRoute

### Community 102 - "JapaTrackerWhatsAppConfig"
Cohesion: 0.20
Nodes (3): JapaTrackerConfigRepository, JapaTrackerWhatsAppConfig, Record

### Community 107 - "ChildEventListener"
Cohesion: 0.24
Nodes (3): BroadcastNotificationWatcher, ValueEventListener, ChildEventListener

### Community 166 - "PopupBannerRepository.kt"
Cohesion: 0.32
Nodes (3): PopupBannerRepository, PopupBannerData, PopupBannerResponse

### Community 174 - "JapaItem"
Cohesion: 0.33
Nodes (3): JapaItem, JapaDiffCallback, JapaDiffCallback

### Community 175 - ".parseList"
Cohesion: 0.29
Nodes (3): TypeToken, TypeToken, TypeToken

## Knowledge Gaps
- **20 isolated node(s):** `SUPERADMIN`, `ADMIN`, `USER`, `GUEST`, `DEFAULT` (+15 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 397 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **225 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `LogUtils` connect `LogUtils` to `ContentListFragment.kt`, `BaseActivity`, `NotificationRenderer.java`, `PushInboxFragment.kt`, `NotificationInboxRepository`, `HomeConfigRepository`, `AuthRepository`, `JapaDashboardViewModel.kt`, `SharedPref`, `JapaDashboardRepository.kt`, `ForceStartJapaSubmitDialog.kt`, `MessageDialog.kt`, `HomeBannerDialog.java`, `.logException`, `JapaRepository`, `AdminInboxFragment.kt`, `PopupBannerRepository.kt`, `launch`, `AdminPushFragment.kt`, `await`, `AdminUsersFragment.kt`, `LoginViewModel.kt`, `StartJapaPhoneDialog.kt`, `ViewHolder`, `lifecyclescope`, `AdminListFragment.kt`, `.onCreateView`, `.getInstance`, `MainJapaTrackerActivity.kt`, `AdminForceUpdateFragment.kt`, `LoginActivity.kt`, `HomeFragment.kt`, `.syncToRealtimeDb`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **What connects `SUPERADMIN`, `ADMIN`, `USER` to the rest of the system?**
  _20 weakly-connected nodes found - possible missing edges._
- **Should `ContentListFragment.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06240084611316764 - nodes in this community are weakly interconnected._
- **Why does `ParticipantJapaEntity` connect `ParticipantJapaEntity` to `JapaDashboardMetrics.kt`, `JapaRepository`, `KotiJapaWeeks`, `JapaTrackerWhatsAppConfig`, `KotiJapaFirebaseRepository`, `JapaDao`, `JapaDashboardViewModel.kt`, `ParticipantJapaAdapter`, `JapaDashboardRepository.kt`, `AppDatabase`, `JapaDashboardFragment.kt`, `ParticipantJapaListFragment.kt`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._
- **Should `BaseActivity` be split into smaller, more focused modules?**
  _Cohesion score 0.0907258064516129 - nodes in this community are weakly interconnected._
- **Why does `JapaItem` connect `JapaItem` to `databindingutil`, `JapaSelectionFragment.kt`, `CompletedJapaDialogFragment.kt`, `HistoryFragment.kt`, `JapaDatabase`, `JapaFlowDataSourceImpl`, `JapaAdapter`, `JapaSelectionViewModel`, `JapaModuleRegistry`, `JapaItem`, `HistoryViewModel`, `HistoryAdapter`, `JapaViewModel`?**
  _High betweenness centrality (0.044) - this node is a cross-community bridge._
- **Should `NotificationRenderer.java` be split into smaller, more focused modules?**
  _Cohesion score 0.09619450317124736 - nodes in this community are weakly interconnected._