# Graph Report - My1Application  (2026-12-28)

## Corpus Check
- 175 files · ~69,392 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 159 file(s) not represented in the graph (top: .xml 131, .mdc 8, (none) 4)

## Summary
- 2171 nodes · 4798 edges · 266 communities (31 shown, 235 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 49 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `13ae9f4a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- FeedRepository.kt
- BaseActivity
- JapaHostFragment
- NotificationRenderer.java
- JapaBaseFragment
- JapaSelectionFragment.kt
- NotificationInboxRepository
- HomeConfigRepository
- PushInboxFragment.kt
- HomeFragment
- VideoPlayerFragment.kt
- JapaDao
- AuthRepository
- HSVJMainActivity
- AdminContentRepository
- JapaDashboardViewModel.kt
- r
- SharedPref
- JapaDashboardRepository.kt
- ForceStartJapaSubmitDialog.kt
- MessageDialog.kt
- HomeBannerDialog.java
- JapaItem
- HistoryViewModel
- JapaDashboardFragment.kt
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
- BaseFragment
- ssdyysbsklbgapp/constants/DefaultJapa.kt
- AdminPushFragment.kt
- AdminUsersFragment.kt
- LogUtils
- JapaDatabase
- LoginViewModel.kt
- JapaDashboardLeaderboardAdapter
- JapaDao
- AppUpdateDialog.java
- StartJapaPhoneDialog.kt
- ViewHolder
- lifecyclescope
- AdminListFragment.kt
- SideMenuAdapter
- Utils.kt
- AdminJapaCategoriesFragment.kt
- MainJapaTrackerActivity
- android.os.Bundle
- .onCreateView
- HomeMenuAdapter
- ListOnlyRecordAdapter
- SettingsFragment.kt
- DeeplinkHandler.kt
- PermissionHelper.kt
- .getInstance
- launch
- JapaDashboardMetrics.kt
- AdminHubFragment.kt
- KotiJapaWeeks
- CompletedJapaDialogFragment.kt
- DriveImageUploader
- AdminForceUpdateFragment.kt
- HeaderTypes
- Record
- color
- JapaFlowDataSourceImpl
- CsvDownloadsSaver.kt
- TextWatcher
- AddJapaDialogFragment.kt
- Japa
- JapaSelectionViewModel
- AppDatabase
- PopupBannerStore
- .showMessageDialog
- AdminFeedImageUploadViewModel.kt
- UsersAdapter
- ParticipantJapaAdapter
- toast
- AlertDialog
- ContentDetailsFragment.kt
- Constants
- launch
- DateUtils
- HSVJMainActivity.kt
- ExampleInstrumentedTest.kt
- ContentListFragment.kt
- JapaCompletionDialogFragment.kt
- .syncToRealtimeDb
- SankalpFragment.kt
- HistoryFragment.kt
- ChildEventListener
- ExampleUnitTest.kt
- KotiParticipantsCsvExporter
- DriveUploadException
- AdminJapaDashboardFragment.kt
- JapaCategoryFragment.kt
- AdminKotiParticipantsExportViewModel.kt
- PopupBannerRepository.kt
- FeedItem
- AdminSimpleFragments.kt
- StaticPageRepository
- JapaFragment
- Participant
- JapaAdapter
- PdfReaderFragment.kt
- WebViewFragment.kt
- JapaSession
- MoreFragment.kt
- JapaCategoryConfigItem
- JapaTrackerWhatsAppConfig
- Record
- AddRemarksDialogFragment.kt
- AppFirebaseMessagingService.kt

## God Nodes (most connected - your core abstractions)
1. `HSVJMainActivity` - 54 edges
2. `ParticipantJapaEntity` - 49 edges
3. `AdminContentRepository` - 48 edges
4. `JapaItem` - 45 edges
5. `LogUtils` - 43 edges
6. `AuthRepository` - 40 edges
7. `HomeFragment` - 39 edges
8. `BaseFragment` - 37 edges
9. `SharedPref` - 32 edges
10. `UserRole` - 31 edges

## Surprising Connections (you probably didn't know these)
- `HSVJMainActivity` --implements--> `JapaShellHost`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/HSVJMainActivity.kt → japamodule/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/japa/di/JapaShellHost.kt
- `JapaFlowDataSourceImpl` --implements--> `JapaFlowDataSource`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/japa/JapaFlowDataSourceImpl.kt → japamodule/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/japa/di/JapaFlowDataSource.kt
- `JapaDashboardFragment` --calls--> `JapaDashboardLeaderboardAdapter`  [INFERRED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/JapaDashboardFragment.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/JapaDashboardLeaderboardAdapter.kt
- `ParticipantJapaListFragment` --calls--> `ParticipantJapaAdapter`  [INFERRED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/ParticipantJapaListFragment.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/kotijapa/ParticipantJapaAdapter.kt
- `KotiParticipantsCsvExporter` --references--> `KotiJapaFirebaseRepository`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/data/kotijapa/KotiParticipantsCsvExporter.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/data/kotijapa/KotiJapaFirebaseRepository.kt

## Import Cycles
- None detected.

## Communities (266 total, 235 thin omitted)

### Community 0 - "FeedRepository.kt"
Cohesion: 0.20
Nodes (3): FeedRepository, TypeToken, FeedListResponse

### Community 3 - "NotificationRenderer.java"
Cohesion: 0.10
Nodes (4): NotificationRenderer, CustomTarget<Bitmap>, CustomTarget<Bitmap>, DeepLinking

### Community 6 - "NotificationInboxRepository"
Cohesion: 0.15
Nodes (5): NotificationInboxRepository, TypeToken, InboxListResponse, InboxMessage, MarkReadResponse

### Community 7 - "HomeConfigRepository"
Cohesion: 0.14
Nodes (6): HomeConfigRepository, TypeToken, HomeConfig, HomeMenuItem, JapaDashboardPlacement, SideMenuItem

### Community 8 - "PushInboxFragment.kt"
Cohesion: 0.19
Nodes (3): InboxAdapter, PushInboxFragment, VH

### Community 11 - "JapaDao"
Cohesion: 0.12
Nodes (3): JapaDao, AppSettings, User

### Community 14 - "AdminContentRepository"
Cohesion: 0.11
Nodes (7): AdminContentRepository, TypeToken, TypeToken, TypeToken, TypeToken, FeedItem, HomeBannerItem

### Community 20 - "MessageDialog.kt"
Cohesion: 0.09
Nodes (3): IDialogCallbacks, BaseDialog, MessageDialog

### Community 22 - "JapaItem"
Cohesion: 0.10
Nodes (5): JapaItem, JapaFlowDataSource, JapaModule, JapaDiffCallback, JapaDiffCallback

### Community 23 - "HistoryViewModel"
Cohesion: 0.24
Nodes (5): FilterType, ALL, COMPLETED, IN_PROGRESS, HistoryViewModel

### Community 27 - "AppUpdateDialog"
Cohesion: 0.23
Nodes (5): AppUpdateDialog, View.OnClickListener, View.OnClickListener, View.OnClickListener, IUpdateCallback

### Community 28 - "ParticipantJapaListFragment.kt"
Cohesion: 0.06
Nodes (3): GoogleDriveCredentialProvider, AdminFeedImageUploadFragment, ParticipantJapaListFragment

### Community 29 - "UserRole"
Cohesion: 0.13
Nodes (6): rolesAllow(), UserRole, ADMIN, GUEST, SUPERADMIN, USER

### Community 30 - "ParticipantJapaEntity"
Cohesion: 0.14
Nodes (4): JapaTrackerFirebaseRepository, KotiJapaFirebaseRepository, ParticipantJapaEntity, Diff

### Community 34 - "JapaRepository"
Cohesion: 0.15
Nodes (3): JapaRepository, SyncResult, UpsertResult

### Community 46 - "JapaDashboardLeaderboardAdapter"
Cohesion: 0.24
Nodes (4): LeaderboardRow, Diff, JapaDashboardLeaderboardAdapter, VH

### Community 50 - "ViewHolder"
Cohesion: 0.22
Nodes (4): VH, VH, RecordAdapter, ViewHolder

### Community 61 - "SettingsFragment.kt"
Cohesion: 0.05
Nodes (9): LoginActivity, BaseActivity, SettingsFragment, BaseFragment, LanguageAdapter, LanguageViewHolder, LanguageSelectionDialogFragment, Language (+1 more)

### Community 65 - "launch"
Cohesion: 0.08
Nodes (13): CategorySource, DEFAULT, FIREBASE, JapaCategory, JapaCategoryRemoteSource, TypeToken, RemoteCategory, RemoteEnvelope (+5 more)

### Community 66 - "JapaDashboardMetrics.kt"
Cohesion: 0.14
Nodes (4): JapaDashboardMetrics, JapaDashboardUiState, PieSlice, JapaDashboardViewModel

### Community 70 - "CompletedJapaDialogFragment.kt"
Cohesion: 0.25
Nodes (5): Action, RESTART, START_NEW, VIEW_HISTORY, CompletedJapaDialogFragment

### Community 73 - "HeaderTypes"
Cohesion: 0.22
Nodes (8): OnFragmentInteractionListener, HeaderTypes, ALLIMAGES, ARROWTITLE, ONLYIMAGE, ONLYTITLE, REDARROW, TITLECNT

### Community 86 - "AdminFeedImageUploadViewModel.kt"
Cohesion: 0.29
Nodes (3): FirebaseFeedRepository, AdminFeedImageUploadViewModel, PendingUpload

### Community 94 - "launch"
Cohesion: 0.09
Nodes (6): NavigationDestination, LOGIN, MAIN, SplashViewModel, JapaModuleRegistry, SankalpViewModel

### Community 96 - "HSVJMainActivity.kt"
Cohesion: 0.18
Nodes (3): JapaCategoryIds, JapaDeeplinkRouter, StartJapaRoute

### Community 98 - "ContentListFragment.kt"
Cohesion: 0.13
Nodes (3): ContentListFragment, FeedsAdapter, VH

### Community 106 - "HistoryFragment.kt"
Cohesion: 0.14
Nodes (3): HistoryAdapter, HistoryViewHolder, HistoryFragment

### Community 107 - "ChildEventListener"
Cohesion: 0.18
Nodes (3): BroadcastNotificationWatcher, ValueEventListener, ChildEventListener

### Community 119 - "KotiParticipantsCsvExporter"
Cohesion: 0.27
Nodes (3): KotiParticipantsCsvExporter, NoParticipantsException, CsvFormats

### Community 127 - "DriveUploadException"
Cohesion: 0.22
Nodes (8): DriveUploadException, FirebaseWriteFailed, GoogleAccountRequired, ImageOpenFailed, OAuthTokenFailed, PermissionFailed, UploadFailed, UserNotSignedIn

### Community 166 - "PopupBannerRepository.kt"
Cohesion: 0.26
Nodes (3): PopupBannerRepository, PopupBannerData, PopupBannerResponse

## Knowledge Gaps
- **27 isolated node(s):** `FirebaseWriteFailed`, `GoogleAccountRequired`, `ImageOpenFailed`, `OAuthTokenFailed`, `PermissionFailed` (+22 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 435 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **235 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `LogUtils` connect `LogUtils` to `FeedRepository.kt`, `BaseActivity`, `AppFirebaseMessagingService.kt`, `NotificationRenderer.java`, `NotificationInboxRepository`, `HomeConfigRepository`, `PushInboxFragment.kt`, `AuthRepository`, `JapaDashboardViewModel.kt`, `SharedPref`, `JapaDashboardRepository.kt`, `ForceStartJapaSubmitDialog.kt`, `MessageDialog.kt`, `HomeBannerDialog.java`, `.logException`, `AdminInboxFragment.kt`, `PopupBannerRepository.kt`, `AdminPushFragment.kt`, `StaticPageRepository`, `AdminSimpleFragments.kt`, `AdminUsersFragment.kt`, `LoginViewModel.kt`, `AppUpdateDialog.java`, `StartJapaPhoneDialog.kt`, `ViewHolder`, `lifecyclescope`, `AdminListFragment.kt`, `android.os.Bundle`, `ListOnlyRecordAdapter`, `SettingsFragment.kt`, `AdminForceUpdateFragment.kt`, `HomeFragment.kt`, `.syncToRealtimeDb`, `ChildEventListener`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **What connects `FirebaseWriteFailed`, `GoogleAccountRequired`, `ImageOpenFailed` to the rest of the system?**
  _27 weakly-connected nodes found - possible missing edges._
- **Should `BaseActivity` be split into smaller, more focused modules?**
  _Cohesion score 0.09885057471264368 - nodes in this community are weakly interconnected._
- **Why does `ParticipantJapaEntity` connect `ParticipantJapaEntity` to `Record`, `JapaDashboardMetrics.kt`, `JapaRepository`, `Participant`, `JapaDao`, `JapaDashboardViewModel.kt`, `Japa`, `JapaDashboardRepository.kt`, `AppDatabase`, `JapaDashboardFragment.kt`, `ParticipantJapaAdapter`, `ParticipantJapaListFragment.kt`?**
  _High betweenness centrality (0.057) - this node is a cross-community bridge._
- **Should `NotificationRenderer.java` be split into smaller, more focused modules?**
  _Cohesion score 0.09966777408637874 - nodes in this community are weakly interconnected._
- **Why does `AuthRepository` connect `AuthRepository` to `HSVJMainActivity.kt`, `HomeFragment.kt`, `DriveImageUploader`, `DriveImageUploader.kt`, `AdminSimpleFragments.kt`, `Record`, `AdminUsersFragment.kt`, `HSVJMainActivity`, `LoginViewModel.kt`, `ListOnlyRecordAdapter`, `MoreFragment.kt`, `AdminListFragment.kt`, `AdminFeedImageUploadViewModel.kt`, `MainJapaTrackerActivity`, `ParticipantJapaListFragment.kt`, `UserRole`?**
  _High betweenness centrality (0.038) - this node is a cross-community bridge._
- **Should `HomeConfigRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.14260249554367202 - nodes in this community are weakly interconnected._