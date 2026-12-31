# Settings views for listeners and administrators

Approved design for the Settings landing page.

## Navigation

Rename Misc to Settings and show app preferences directly. Keep horizontal swipes for
home pages. Administrators can tap App or Server in a segmented control at the bottom
of each list. Both views open at the bottom and scroll toward earlier sections.
Keep Appearance near the bottom of App, and Libraries and Server settings
near the bottom of Server. Keep account actions near the top. The selector scrolls
with the content. Omit the top app bar. Other users see only App content, without
the selector or default-view preference.

Switching views adds no Back history. Preserve existing offline access to Server for
administrators, including when their role comes from cached account data.

## Default and current view

The **Open Server by default** switch controls the default settings view. Show
“Show Server when entering Settings” beneath the label. Off opens App and on opens
Server. Start off for everyone, including existing administrators. Tapping anywhere
in the row saves the change immediately and leaves the current view in place.
Switching views never changes the preference.

Entering from another home page applies the default and resets both scroll positions.
During a visit, preserve each view's scroll position independently. Returning from a
child screen restores the view and position the user left.
When a fresh launch opens Settings, use the default. Rotation and normal background
and resume transitions preserve the current view.

The preference survives restarts, updates, rotation and forced re-login. Full logout
and account changes clear it. If admin access is revoked, show App immediately and
retain the saved preference in case access returns.

## Content

Both views use connected rows with no leading icons. Use trailing chevrons for
navigation and a switch for the default view. Keep supporting text only where
it explains something the title leaves unclear.
Keep existing permission checks and dedicated administration screens.

| App group | Contents |
| --- | --- |
| Account | User identity, role, change password, re-login, log out |
| Version | App version |
| Listening | Notification, Podcast, Listening session preferences, Player, Playback |
| Personalization | Open Server by default, Home screen, Widget |
| Appearance | Dark mode, dynamic theme |

| Server group | Contents |
| --- | --- |
| Services | RSS feeds, Email management, Apprise notifications |
| Maintenance | Backups, Logs, Metadata utilities |
| Activity | Open sessions, Listening sessions |
| Management | API keys, Authentication, Users, Libraries, Server settings |

Use Listening session preferences to set the default user and page size. Listening
sessions in Server opens the history administrators can filter and manage.

## Visual details

Use 16dp screen margins, 24dp between sections and 2dp between connected rows.
Round the outside corners of a group more than the inside corners. Use 20dp
chevrons and minimum heights of 56dp for one line and 72dp for two. Allow rows
to grow with text size. Crossfade between views over 150–200ms.

Show the username and a subtle role label in a separate non-interactive row.
Use the error color for Log out text and neutral styling for Re-login. Keep both
confirmation dialogs.

## Search

In the first phase, keep the floating search button on App only, hiding it during
scrolling. Index Open Server by default for administrators only. Preserve existing
search targets and child-screen navigation. A result targeting the landing page
returns to App, scrolls to the preference and highlights it without opening a
second Settings screen. A later phase will add server results to the same search,
grouped by view and filtered by permission.

## Implementation boundaries

Limit the visual redesign to the two landing views. Reuse MySegmentedButton.
Use SettingsGroup for headings, spacing and connected corners, SettingsNavigationRow
for links, SettingsSwitchRow for toggles and SettingsActionRow for account actions.
Keep existing child screens, confirmation flows and logout error handling.

Expose a single accessible switch per toggle row. Announce the selected segment
and meaningful row labels. Exclude decorative chevrons from accessibility output,
including the incorrect “Remove genre” announcement. Respect reduced motion.

## Acceptance checks

- Capture regular App, administrator App and administrator Server screenshots.
  Include dark theme and large text. Check that controls and labels remain readable.
- Verify administrators can change the default by tapping the row or switch, with
  exactly one toggle per tap. Check persistence and reset across the lifecycle above.
- Check independent scroll positions, Back from child screens, fresh entry,
  rotation, backgrounding, cold launch and horizontal library swipes.
- Verify loss and restoration of admin access, including visibility of the switch,
  selector and search result. Check offline behavior with a cached administrator.
- Verify search navigation and highlighting, including the new switch. Update tests
  that previously selected one of two identically named Settings entries.
- Check TalkBack announcements, large fonts and reduced motion.
