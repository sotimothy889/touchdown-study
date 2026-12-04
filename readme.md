# Touchdown Study / Locked In 
A social studying timer app for Android, written in Jetpack Compose. 

## Core features
+ Timed study sessions with custom notes and subject remarks
+ Personal stats tracker
  + Weekly stats bar chart
  + Daily, weekly total
  + Study streak
+ Social features
  + Friends leaderboard (daily, weekly)
  + Live friends status tracker (most recent session, study time)
+ UI customisation
  + Custom app theme color
  + Native system dark/light mode support
  + Material 3 style UI
 
## Screens
+ SignUpScreen
  + Username selection
+ TimerScreen
  + Study timer widget
  + Live friends tracker
+ LeaderboardScreen
  + Daily, weekly leaderboard
+ YouScreen
  + User personal stats
  + Daily, weekly total study time
  + 7-day study time trend
  + Recent sessions
  + UI customization options

## Networking
+ User stats saved in Google Cloud hosted [Flask server](https://github.com/JoanhAlv/Locked-In-Backend-Final)
+ OkHttp, Retrofit for networking module
+ MVVM architecture
+ User creation, query, session creating/ending, user/friends stats

## Development notes
+ Organised with dumb components, modularized into individual files
+ Full MVVM architecture
+ Native Android design system
+ Periodic syncs with API for on-screen data

## Acknowledgements
Developed with the help of Gemini 3.5 Flash-lite with Android Studio agent mode
