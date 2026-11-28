# R8 rules for the release build of :androidApp.
#
# Room, sqlite-bundled, kotlinx-serialization, navigation-compose and Koin ship their own
# consumer rules, so nothing is needed here yet. Add a keep rule only for a crash seen on a
# release build, with a comment saying which class and why.
