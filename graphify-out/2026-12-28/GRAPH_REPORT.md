# Graph Report - My1Application  (2026-12-27)

## Corpus Check
- 171 files · ~68,656 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 158 file(s) not represented in the graph (top: .xml 130, .mdc 8, (none) 4)

## Summary
- 2136 nodes · 4722 edges · 256 communities (31 shown, 225 thin omitted)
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
- .logScreen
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
- RecyclerView
- lifecyclescope
- AdminListFragment.kt
- SideMenuAdapter
- Utils.kt
- .fetchBitmapFromGlide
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
- DriveImageUploader
- HeaderTypes
- Record
- AdminFeedImageUploadFragment.kt
- JapaFlowDataSourceImpl
- BaseActivity
- TextWatcher
- BaseDialog.kt
- AddJapaDialogFragment.kt
- LoginActivity.kt
- JapaSelectionViewModel
- AppDatabase
- PopupBannerStore
- .showMessageDialog
- AdminFeedImageUploadViewModel.kt
- UsersAdapter
- GoogleDriveCredentialProvider
- toast
- r
- ContentDetailsFragment.kt
- Constants
- SplashViewModel.kt
- DateUtils
- HSVJMainActivity.kt
- ExampleInstrumentedTest.kt
- ContentListFragment.kt
- JapaCompletionDialogFragment.kt
- .syncToRealtimeDb
- SankalpFragment.kt
- .onCreate
- HistoryFragment.kt
- ChildEventListener
- ExampleUnitTest.kt
- JapaModuleRegistry
- DriveUploadException
- AdminJapaDashboardFragment.kt
- User
- AppUser
- PopupBannerRepository.kt
- FeedItem
- AdminSimpleFragments.kt
- StaticPageRepository
- JapaFragment
- Participant
- JapaAdapter
- PdfReaderFragment.kt
- WebViewFragment.kt
- Intent
- LanguageSelectionDialogFragment.kt
- OnItemSelectedListener
- .setupAdapters

## God Nodes (most connected - your core abstractions)
1. `HSVJMainActivity` - 54 edges
2. `ParticipantJapaEntity` - 49 edges
3. `AdminContentRepository` - 48 edges
4. `JapaItem` - 45 edges
5. `LogUtils` - 43 edges
6. `AuthRepository` - 41 edges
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
- `VH` --inherits--> `ViewHolder`  [EXTRACTED]
  app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/admin/AdminInboxFragment.kt → app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/ui/japatracker/RecordAdapter.kt

## Import Cycles
- None detected.

## Communities (256 total, 225 thin omitted)

### Community 0 - "FeedRepository.kt"
Cohesion: 0.19
Nodes (3): FeedRepository, TypeToken, FeedListResponse

### Community 4 - "JapaBaseFragment"
Cohesion: 0.18
Nodes (3): JapaShellHost, JapaBaseFragment, JapaCategoryFragment

### Community 6 - "NotificationInboxRepository"
Cohesion: 0.07
Nodes (9): NotificationInboxRepository, TypeToken, InboxListResponse, InboxMessage, MarkReadResponse, DeeplinkHandler, InboxAdapter, PushInboxFragment (+1 more)

### Community 7 - "HomeConfigRepository"
Cohesion: 0.16
Nodes (4): HomeConfigRepository, TypeToken, HomeConfig, JapaDashboardPlacement

### Community 10 - "VideoPlayerFragment.kt"
Cohesion: 0.10
Nodes (3): InstagramReelHelper, VideoPlayerFragment, YouTubePlayerHelper

### Community 11 - "JapaDao"
Cohesion: 0.12
Nodes (3): JapaDao, Japa, JapaSession

### Community 14 - "AdminContentRepository"
Cohesion: 0.05
Nodes (12): AdminContentRepository, TypeToken, TypeToken, TypeToken, TypeToken, AppUpdateConfig, FeedItem, JapaCategoryConfigDefaults (+4 more)

### Community 22 - "JapaItem"
Cohesion: 0.11
Nodes (5): JapaItem, JapaFlowDataSource, JapaModule, JapaDiffCallback, JapaDiffCallback

### Community 23 - "HistoryViewModel"
Cohesion: 0.19
Nodes (5): FilterType, ALL, COMPLETED, IN_PROGRESS, HistoryViewModel

### Community 27 - "AppUpdateDialog"
Cohesion: 0.18
Nodes (5): AppUpdateDialog, View.OnClickListener, View.OnClickListener, View.OnClickListener, IUpdateCallback

### Community 29 - "UserRole"
Cohesion: 0.14
Nodes (6): rolesAllow(), UserRole, ADMIN, GUEST, SUPERADMIN, USER

### Community 30 - "ParticipantJapaEntity"
Cohesion: 0.11
Nodes (4): JapaTrackerFirebaseRepository, KotiJapaFirebaseRepository, ParticipantJapaEntity, Diff

### Community 34 - "JapaRepository"
Cohesion: 0.15
Nodes (3): JapaRepository, SyncResult, UpsertResult

### Community 35 - "RecyclerView"
Cohesion: 0.21
Nodes (3): HomeBannerItem, BannerSliderAdapter, VH

### Community 42 - "LogUtils"
Cohesion: 0.15
Nodes (3): Rtdb, AppFirebaseMessagingService, LogUtils

### Community 46 - "JapaDashboardLeaderboardAdapter"
Cohesion: 0.20
Nodes (4): LeaderboardRow, Diff, JapaDashboardLeaderboardAdapter, VH

### Community 50 - "RecyclerView"
Cohesion: 0.05
Nodes (11): VH, FeedsAdapter, VH, RecordAdapter, ViewHolder, Holder, ParticipantJapaAdapter, LanguageAdapter (+3 more)

### Community 51 - "lifecyclescope"
Cohesion: 0.17
Nodes (3): JapaTrackerConfigRepository, JapaTrackerWhatsAppConfig, AdminJapaTrackerWhatsAppFragment

### Community 59 - "HomeMenuAdapter"
Cohesion: 0.20
Nodes (3): HomeMenuItem, HomeMenuAdapter, VH

### Community 65 - "launch"
Cohesion: 0.07
Nodes (14): MoreFragment, CategorySource, DEFAULT, FIREBASE, JapaCategory, JapaCategoryRemoteSource, TypeToken, RemoteCategory (+6 more)

### Community 66 - "JapaDashboardMetrics.kt"
Cohesion: 0.18
Nodes (4): JapaDashboardMetrics, JapaDashboardUiState, PieSlice, JapaDashboardViewModel

### Community 70 - "CompletedJapaDialogFragment.kt"
Cohesion: 0.25
Nodes (5): Action, RESTART, START_NEW, VIEW_HISTORY, CompletedJapaDialogFragment

### Community 73 - "HeaderTypes"
Cohesion: 0.22
Nodes (8): OnFragmentInteractionListener, HeaderTypes, ALLIMAGES, ARROWTITLE, ONLYIMAGE, ONLYTITLE, REDARROW, TITLECNT

### Community 86 - "AdminFeedImageUploadViewModel.kt"
Cohesion: 0.25
Nodes (3): FirebaseFeedRepository, AdminFeedImageUploadViewModel, PendingUpload

### Community 90 - "r"
Cohesion: 0.17
Nodes (3): displayMessage(), AddRemarksDialogFragment, CompleteJapaConfirmationDialogFragment

### Community 94 - "SplashViewModel.kt"
Cohesion: 0.18
Nodes (4): NavigationDestination, LOGIN, MAIN, SplashViewModel

### Community 96 - "HSVJMainActivity.kt"
Cohesion: 0.12
Nodes (4): SplashActivity, JapaCategoryIds, JapaDeeplinkRouter, StartJapaRoute

### Community 107 - "ChildEventListener"
Cohesion: 0.18
Nodes (3): BroadcastNotificationWatcher, ValueEventListener, ChildEventListener

### Community 127 - "DriveUploadException"
Cohesion: 0.20
Nodes (8): DriveUploadException, FirebaseWriteFailed, GoogleAccountRequired, ImageOpenFailed, OAuthTokenFailed, PermissionFailed, UploadFailed, UserNotSignedIn

### Community 159 - "User"
Cohesion: 0.21
Nodes (3): JapaDatabase, AppSettings, User

### Community 166 - "PopupBannerRepository.kt"
Cohesion: 0.22
Nodes (4): PopupBannerRepository, PopupBannerData, PopupBannerResponse, StaticPageContent

## Knowledge Gaps
- **27 isolated node(s):** `UserNotSignedIn`, `GoogleAccountRequired`, `OAuthTokenFailed`, `ImageOpenFailed`, `UploadFailed` (+22 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 422 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **225 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `LogUtils` connect `LogUtils` to `FeedRepository.kt`, `BaseActivity`, `NotificationRenderer.java`, `NotificationInboxRepository`, `HomeConfigRepository`, `AuthRepository`, `AdminContentRepository`, `JapaDashboardViewModel.kt`, `SharedPref`, `JapaDashboardRepository.kt`, `ForceStartJapaSubmitDialog.kt`, `MessageDialog.kt`, `HomeBannerDialog.java`, `.logException`, `AdminInboxFragment.kt`, `PopupBannerRepository.kt`, `AdminPushFragment.kt`, `AdminSimpleFragments.kt`, `AdminUsersFragment.kt`, `LoginViewModel.kt`, `Intent`, `AppUpdateDialog.java`, `StartJapaPhoneDialog.kt`, `RecyclerView`, `lifecyclescope`, `AdminListFragment.kt`, `.getInstance`, `MainJapaTrackerActivity.kt`, `BaseDialog.kt`, `LoginActivity.kt`, `HomeFragment.kt`, `.syncToRealtimeDb`, `ChildEventListener`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **What connects `UserNotSignedIn`, `GoogleAccountRequired`, `OAuthTokenFailed` to the rest of the system?**
  _27 weakly-connected nodes found - possible missing edges._
- **Should `BaseActivity` be split into smaller, more focused modules?**
  _Cohesion score 0.12987012987012986 - nodes in this community are weakly interconnected._
- **Why does `ParticipantJapaEntity` connect `ParticipantJapaEntity` to `JapaDashboardMetrics.kt`, `JapaRepository`, `KotiJapaWeeks`, `Record`, `Participant`, `JapaDao`, `JapaDashboardViewModel.kt`, `JapaDashboardRepository.kt`, `AppDatabase`, `RecyclerView`, `JapaDashboardFragment.kt`, `ParticipantJapaListFragment.kt`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Should `NotificationInboxRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06768388106416276 - nodes in this community are weakly interconnected._
- **Why does `JapaItem` connect `JapaItem` to `JapaSelectionFragment.kt`, `CompletedJapaDialogFragment.kt`, `HistoryFragment.kt`, `JapaDatabase`, `JapaFlowDataSourceImpl`, `JapaAdapter`, `RecyclerView`, `JapaSelectionViewModel`, `JapaModuleRegistry`, `HistoryViewModel`, `JapaViewModel`, `r`, `SplashViewModel.kt`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._
- **Should `HomeFragment` be split into smaller, more focused modules?**
  _Cohesion score 0.13756613756613756 - nodes in this community are weakly interconnected._