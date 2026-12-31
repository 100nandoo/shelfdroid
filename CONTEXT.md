# ShelfDroid

ShelfDroid is an Android client for an Audiobookshelf server. Its context is browsing, playing, downloading, and administering audiobook and podcast media from that server.

## Language

### Media catalog

**Audiobookshelf server**:
The remote server that stores media, metadata, users, and administrative settings for ShelfDroid.
_Avoid_: Backend, API

**Catalog**:
The ShelfDroid view of the media available on an **Audiobookshelf server**, spanning **Libraries**, **Library folders**, and **Library items** for browsing and management.
_Avoid_: Response bucket, inventory, listing

**Library data synchronization**:
The reconciliation of ShelfDroid's locally cached **Libraries** and **Library items** with the corresponding data on the Audiobookshelf server. It excludes user, listening, and administrative data.
_Avoid_: Home refresh, full refresh, remote sync

**Library**:
A server-managed collection of media of a single primary kind, exposed in ShelfDroid as either a book library or a podcast library.
_Avoid_: Shelf, folder

**Library administration**:
The administrator-only management of a **Library** lifecycle, ordering, configuration, scanning, and metadata matching on an **Audiobookshelf server**. It is distinct from browsing the **Catalog**.
_Avoid_: Library settings, Catalog management

**Library scan**:
An administrative operation that asks the **Audiobookshelf server** to reconcile a **Library** with its configured **Library folders**.
_Avoid_: Library data synchronization, refresh

**Book matching**:
An administrative bulk operation that asks the **Audiobookshelf server** to fill missing **Book** details and cover art from a Library's configured metadata provider without overwriting existing details.
_Avoid_: Library scan, metadata editing, match all

**Server task**:
A long-running operation tracked by the **Audiobookshelf server**, such as a **Library scan** or **Book matching**, whose acceptance, progress, and completion are distinct states.
_Avoid_: Request, background job, app task

**Server folder**:
A directory on the Audiobookshelf server that can be selected as a library's media location.
_Avoid_: Device folder, local folder

**Library folder**:
A server-reported folder inside a **Library** that ShelfDroid may present as a placement target when creating or organizing a **Library item**.
_Avoid_: Podcast folder, path, directory

**Library item**:
A single media entry inside a library that ShelfDroid can open, play, edit, or download files from.
_Avoid_: Item, media object

**Book**:
A library item representing an audiobook, potentially as a single track or multiple tracks.
_Avoid_: Book file, title

**Library item added date**:
The calendar date, in the device's local time zone, when a **Library item** was added to its server **Library**. For a **Podcast**, this refers to the podcast itself, independently of its **Episodes**.
_Avoid_: Download date, episode published date

**Book duration**:
The total audio runtime of a **Book**, independent of its listening **Progress**.
_Avoid_: Remaining time, listening time

**ASIN**:
The Audible catalog identifier stored on a **Book** and usable as a direct search value for Audible-backed metadata lookup.
_Avoid_: Search ID, product code

**Podcast**:
A library item representing a podcast feed that contains episodes.
_Avoid_: Show, channel

**Podcast source feed**:
The original upstream feed URL stored on a **Podcast** and used by the Audiobookshelf server to discover and import **Episodes**.
_Avoid_: RSS feed, subscription link

**Episode**:
A playable unit inside a podcast.
_Avoid_: Track, chapter

**Episode published date**:
The date on which a podcast **Episode** was published.
_Avoid_: pubDate, published timestamp

**Episode update cutoff**:
The date and time after which the Audiobookshelf server should look for new **Episodes** when running an **Episode update check** for a **Podcast**.
_Avoid_: lastEpisodeCheck, last checked

**Chapter**:
A named segment within a book or podcast episode.
_Avoid_: Track

**Series**:
A named server-managed sequence that groups related **Books**, optionally with per-book ordering.
_Avoid_: Saga, sequence list

**Collection**:
A named server-managed grouping of **Library items** curated together outside the normal library hierarchy.
_Avoid_: Playlist, folder

**Library file**:
An individual file attached to a library item, such as an audio file, cover-related file, or other stored asset.
_Avoid_: Download, attachment

### Playback and access

**Mini player**:
The compact presentation of **Current playback** that remains visible while browsing ShelfDroid.
_Avoid_: Small player

**Player widget**:
The home-screen presentation of **Current playback**, using the same cover image, title, and author as the **Mini player** and **Expanded player**. Pausing or hiding those players does not remove the current media; the widget is empty only when no media is selected.
_Avoid_: Mini player

**Player widget preview**:
The sample presentation of the **Player widget** in the widget picker, showing curated book content independently of the listener's library or **Current playback**.
_Avoid_: Current playback, Studio preview

**Expanded player**:
The full-screen presentation of **Current playback**, opened from the **Mini player** and collapsed back to it.
_Avoid_: Big player

**Seek interval**:
The amount of playback time moved by one forward or backward seek action. Listeners choose each direction independently, and each choice applies across playback controls.
_Avoid_: Skip duration, seek speed

**Playback speed step**:
The spacing between adjacent speed choices in the **Expanded player**. Listeners choose between 0.25× and 0.2× independently of the **Playback speed notification mode** and **Playback speed cycle**.
Enabling 0.2× steps moves any speed outside 0.6×–1.8× to the nearest endpoint.
_Avoid_: Speed mode, playback speed cycle

**Media notification action**:
A listener-selectable control in the Android media notification, such as sleep timer, next chapter, or playback speed.
_Avoid_: Notification rule, server notification action

**Media notification player presentation**:
The listener's choice of player presentation shown when the Android media notification is tapped: Expanded player or Mini player.
_Avoid_: Media notification tap destination, notification click target, player size

**Media notification opening screen**:
The listener's choice of screen beneath the player when the Android media notification is tapped: Home or Media details. Media details means the current Book's detail screen or the current Episode's detail screen within its Podcast.
_Avoid_: Player presentation, notification click target

**Sleep timer notification mode**:
The listener's choice of how the sleep-timer **Media notification action** behaves: Toggle starts or cancels a timer; Cyclical advances through a **Sleep timer cycle**.
_Avoid_: Timer type, repeating timer

**Sleep timer cycle**:
An ordered sequence of listener-enabled preset durations and Off, advanced by tapping the sleep-timer **Media notification action**. It excludes custom durations and End of chapter.
_Avoid_: Recurring timer, repeating timer

**Playback speed notification mode**:
The listener's choice of how the playback-speed **Media notification action** behaves: Toggle switches between 1× and a chosen target speed; Cyclical advances through a **Playback speed cycle**.
_Avoid_: Speed type, playback mode

**Playback speed cycle**:
An ordered list of playback speeds that the listener advances through by tapping the playback-speed media notification action.
_Avoid_: Speed increment, playback-speed picker

**Track**:
An individual downloadable or playable audio file belonging to a book.
_Avoid_: Chapter, episode

**Download**:
A local copy of server media or a server-exported file that ShelfDroid stores on the Android device for offline access.
_Avoid_: Stream, library file

**Book download batch**:
One user-initiated download of a **Book**, which may enqueue multiple **Track** downloads but should be presented as a single book-scoped download operation in the UI and notifications, with progress represented at the batch level such as completed tracks over total tracks.
_Avoid_: Track download, file batch

**Progress**:
The listener's current completion state for a playable media unit.
_Avoid_: Position, status

**Progress recency**:
The recency of the listener's last **Progress** update for a media context. For a **Book**, it comes from the book's own **Progress**. For a **Podcast**, it comes from the most recent **Episode** progress update, including finished episodes.
_Avoid_: Last listened, progress timestamp, recent activity

**Current playback**:
The locally active playable media context inside ShelfDroid, derived from on-device player state and used for now-playing UI. It is not the same as an **Open session**, which is server-tracked by the Audiobookshelf server.
_Avoid_: Open session, now playing state

**Listening session**:
A recorded playback session reported by the server for a user, device, item, and time range.
_Avoid_: Session, player state

**Open session**:
An active server-tracked playback session for a user on a specific client, where one server may hold many open sessions and one user may own more than one of them concurrently.
_Avoid_: Listening session, current player

### Settings

**Default settings view**:
The administrator’s choice of **App view** or **Server view** when entering Settings from another home page. Switching views during a visit leaves this preference unchanged.
_Avoid_: Last selected view

**App view**:
The part of Settings where a **User** manages **Local app preferences** and their personal listening experience.
_Avoid_: Client view, Client settings

**Server view**:
The administrator-only part of Settings for managing and monitoring the **Audiobookshelf server**. It includes **Server settings** alongside tools such as backups and logs.
_Avoid_: Server settings when referring to the entire view

### Administration

**Admin data**:
The server-managed **Users** and tags that ShelfDroid caches for administrative workflows. It excludes the media **Catalog** and listening data.
_Avoid_: Admin catalog, Catalog, user stats

**Item metadata utils**:
An administrator-only group of server-wide tools for managing **Tags**, **Genres**, and **Custom metadata providers**. It is separate from editing one **Library item**.
_Avoid_: Item metadata editor, bulk editor

**Tag**:
A server-managed classification value applied to one or more **Books** or **Podcasts**. Tags may also define a **User**'s access to catalog content.
_Avoid_: Label, keyword

**Genre**:
A server-managed classification value applied to one or more **Books** or **Podcasts**.
_Avoid_: Category

**Custom metadata provider**:
An administrator-configured external metadata source that the **Audiobookshelf server** can use when finding metadata for a **Book**. Removing a provider returns any **Library** using it to the server's default metadata source.
_Avoid_: Search provider, metadata API

**Backup**:
A server backup artifact that can be created, downloaded, uploaded, restored, or deleted from ShelfDroid.
_Avoid_: Export, snapshot

**User**:
An Audiobookshelf account that can sign in to the server and consume or administer media through ShelfDroid.
_Avoid_: Listener, account

**API key**:
A server credential owned by a user and managed separately from username-password login.
_Avoid_: Token, session

**Generated RSS feed**:
A public Audiobookshelf server-generated feed for a **Library item**, **Series**, or **Collection** that external podcast clients can subscribe to.
_Avoid_: RSS feed, feed URL

**Server settings**:
The editable Audiobookshelf server configuration exposed through ShelfDroid administrative screens.
_Avoid_: Preferences, app settings

**Email settings**:
The Audiobookshelf server's SMTP configuration and shared send-to-device configuration used for test email delivery and ebook delivery to **E-reader devices**.
_Avoid_: Mail prefs

**Notifications**:
The user-facing name for the administrator-only server-side notification automation area, including the shared service endpoint and server-managed **Notification rules**.
_Avoid_: App notifications

**Apprise notification settings**:
The developer-facing name for the Audiobookshelf server's Apprise integration configuration, including the shared Apprise API endpoint and the set of server-managed **Notification rules**. Use **Notifications** in user-facing copy.
_Avoid_: App notifications

**Notification rule**:
A server-managed rule inside **Apprise notification settings** that listens for one **Notification event** and sends a templated notification to one or more Apprise destinations.
_Avoid_: Alert, webhook, trigger

**Notification event**:
A named Audiobookshelf server event that can trigger a **Notification rule**.
_Avoid_: Hook, callback, app event

**E-reader device**:
A named email delivery destination stored in **Email settings** that users may target when the Audiobookshelf server sends an ebook attachment.
_Avoid_: Kindle address, send target

**E-reader device availability**:
The server-side access policy on an **E-reader device** that determines whether it is available to admins only, all non-guest users, all users, or a specific set of **Users**.
_Avoid_: Device permission, recipient scope

**Episode update check**:
An administrative action that asks the Audiobookshelf server to look for new **Episodes** for a **Podcast**, using a **Podcast source feed**, an **Episode update cutoff**, and a requested maximum number of new episodes to download.
_Avoid_: Add episode, refresh feed, sync podcast

**Podcast auto-download schedule**:
A recurring server-side schedule for a **Podcast** that determines when the Audiobookshelf server should automatically check its **Podcast source feed** for new **Episodes** and auto-download them subject to configured limits.
_Avoid_: Episode check schedule, cron, podcast sync timer

### Authentication

**Authentication settings**:
The server-wide configuration that determines available **Login methods**, login-facing messaging,
and OpenID provider and User-mapping behavior. It is managed separately from **Users** and broader
**Server settings**.
_Avoid_: Auth settings, login settings, authentication management

**Login method**:
A server-advertised way for a **User** to start sign-in to an **Audiobookshelf server**, such as **Local login** or **OpenID login**.
_Avoid_: Auth method, auth mode, provider

**Local login**:
A username-password sign-in path handled by the **Audiobookshelf server** itself.
_Avoid_: Local auth, password auth, regular login

**Password sign-in**:
The user-facing ShelfDroid presentation of **Local login**, where the user enters a username and password. Prefer showing or saying "username and password" directly in product copy; use **Password sign-in** only when a named concept is unavoidable.
_Avoid_: Local login, local auth, regular login, login methods, auth methods

**OpenID login**:
A browser-based sign-in path where the **Audiobookshelf server** delegates user authentication through its configured OpenID provider.
_Avoid_: SSO, OAuth button, external login

**OpenID client secret**:
A credential configured in **Authentication settings** that the **Audiobookshelf server** uses when communicating with its OpenID provider.
_Avoid_: OpenID password, provider password, login secret

**Server access**:
The user-declared way ShelfDroid should reach the current **Audiobookshelf server** during login, either over the Internet or over the local network.
_Avoid_: Remote/local toggle, nearby devices permission

**Login discovery**:
A pre-login `GET /status` check that reads the current **Login methods** and login-facing server messaging before ShelfDroid decides which login UI to show.
_Avoid_: Preflight, auth probe, status ping

**Session recovery**:
The attempt to keep the current signed-in state alive without user input before ShelfDroid asks for credentials again.
_Avoid_: Auto login, refresh loop

**Account switch**:
An intentional login-flow transition where the user leaves the current **User** or **Audiobookshelf server** and signs in as a different user or to a different server.
_Avoid_: Re-login, logout, profile switch

**Forced re-login**:
A recovery flow where ShelfDroid requires the current **User** to sign in again to the current **Audiobookshelf server** after **Session recovery** fails, while preserving local app data and cached content. A **Forced re-login** still obeys the server's current **Login methods** rather than assuming **Local login** remains available.
_Avoid_: Logout, fresh login, account switch

**Full logout**:
An explicit sign-out that clears local authentication state, cached catalog and playback data, transient download state, current playback, and local app preferences instead of recovering the current session.
_Avoid_: Re-login, session recovery

**Local app preferences**:
On-device ShelfDroid preferences controlled by the app rather than the **Audiobookshelf server**, such as theme, list presentation, filters, and sort order.
_Avoid_: Server settings, user settings

**Book author sort criterion**:
An ordering choice available only for a book **Library** that uses an **Author name order** as its primary key and book title as its secondary key. ShelfDroid exposes separate first-name-first and last-name-first criteria rather than one author criterion with a separate formatting preference.
_Avoid_: Author format, author preference

**Author name order**:
The canonical first-name-first or last-name-first representation of a **Book** author name supplied by the **Audiobookshelf server** for display and ordering.
_Avoid_: Author format, parsed author name

**Podcast author**:
The canonical podcast-level author or creator string supplied by the **Audiobookshelf server**. It belongs to the **Podcast**, not to an individual **Episode**, and is not assumed to be a person's name.
_Avoid_: Host, episode author, parsed author name

**Podcast author sort criterion**:
An ordering choice available only for a podcast **Library** that uses the **Podcast author** as its primary key and podcast title as its secondary key. ShelfDroid exposes one Author criterion without person-name reformatting.
_Avoid_: Podcast host sort, author name order

**Cached content**:
Server-derived data kept locally to make ShelfDroid faster or usable between requests, excluding completed **Downloads**.
_Avoid_: Downloads, local app preferences

### Distribution

**F-Droid main repository**:
The curated public F-Droid app repository served from `f-droid.org`, where ShelfDroid can be listed for general discovery and installation.
_Avoid_: Custom repo, private F-Droid

**Upstream release**:
An official ShelfDroid release where the git tag points at the exact source used to produce the published app artifact.
_Avoid_: Post-tag build, release branch artifact

**Reproducible release**:
An **Upstream release** whose published APK can be rebuilt from the tagged source in a matching environment and verified as the same release for distribution trust.
_Avoid_: Best-effort release, unverifiable build

## Relationships

- An **Audiobookshelf server** contains one or more **Libraries**
- ShelfDroid presents one **Catalog** for the current **Audiobookshelf server**
- A **Catalog** contains one or more **Libraries**
- A **Library** may contain many **Library folders**
- A **Library** contains many **Library items**
- **Library administration** belongs to an **Audiobookshelf server** and may affect one or more **Libraries**
- A **Library scan** reconciles one **Library** with its configured **Library folders**
- **Book matching** applies only to a book **Library**
- A **Library scan** or **Book matching** operation may be represented by one **Server task**
- A **Library item** is either a **Book** or a **Podcast**
- A **Tag** may be applied to many **Books** or **Podcasts**
- A **Genre** may be applied to many **Books** or **Podcasts**
- **Item metadata utils** manage **Tags**, **Genres**, and **Custom metadata providers** for an **Audiobookshelf server**
- One use of **Item metadata utils** may affect many **Books** or **Podcasts**
- A **Custom metadata provider** belongs to an **Audiobookshelf server**
- A **Podcast** contains many **Episodes**
- A **Podcast** may have one **Podcast source feed**
- A **Podcast** may have one **Podcast auto-download schedule**
- A **Book** may contain many **Chapters**
- A **Book** may be backed by one or more **Tracks**
- A **Series** groups related **Books**
- A **Collection** groups one or more **Library items**
- A **Library item** may have one or more **Library files**
- A **Download** is derived from server media or a server file and belongs to a device, not to the server catalog
- A **Book download batch** belongs to one **Book** and may enqueue one or more **Track** downloads
- A **Listening session** belongs to one **User** and one server-reported media context
- An **Open session** is the currently active subset of **Listening sessions**
- One **Audiobookshelf server** may have many **Open sessions** at the same time
- One **User** may have multiple **Open sessions** at the same time across clients
- A **Backup** belongs to the **Audiobookshelf server**, not to a specific **Library**
- An **API key** belongs to exactly one **User**
- A **Generated RSS feed** belongs to one **Library item**, **Series**, or **Collection**
- **Server settings** belong to the **Audiobookshelf server**
- **Email settings** belong to the **Audiobookshelf server**
- **Notifications** (the user-facing name for **Apprise notification settings**) belong to the **Audiobookshelf server**
- **Authentication settings** belong to the **Audiobookshelf server**
- **Authentication settings** determine the available **Login methods**
- A **Notification rule** belongs to **Apprise notification settings**
- A **Notification rule** listens for one **Notification event**
- An **E-reader device** belongs to **Email settings**
- An **E-reader device availability** belongs to one **E-reader device**
- A **Login discovery** reads the current **Login methods** for an **Audiobookshelf server**
- A **Login discovery** happens before ShelfDroid selects a **Login method**
- **Password sign-in** presents **Local login** without naming that server capability to the end user
- **Session recovery** happens before **Forced re-login**
- A **Forced re-login** keeps the same **User** and **Audiobookshelf server**
- A **Forced re-login** may require a fresh **Login discovery** before ShelfDroid can show the valid **Login methods**
- An **Account switch** changes the current **User** or **Audiobookshelf server**
- A **Full logout** ends the current local session instead of recovering it
- A **Full logout** clears **Local app preferences** as part of returning ShelfDroid to a factory-reset local state
- **Cached content** excludes completed **Downloads**
- ShelfDroid may be distributed through the **F-Droid main repository**
- Every **Reproducible release** is also an **Upstream release**

## Example dialogue

> **Dev:** "When a user opens a podcast, are they looking at a library item or at episodes directly?"
> **Domain expert:** "They open a **Podcast**, which is a **Library item**; from there they browse its **Episodes**."
>
> **Dev:** "And for audiobooks, should I treat each chapter as a downloadable unit?"
> **Domain expert:** "No. A **Book** may contain **Chapters** for navigation, but downloads are tied to **Tracks** or other **Library files**."
>
> **Dev:** "So a currently playing device entry belongs under open sessions, not backup or progress history?"
> **Domain expert:** "Correct. An **Open session** is active now; the **Audiobookshelf server** may have many of them at once, and one **User** may have several across clients, while a **Listening session** is the recorded playback history."

## Flagged ambiguities

- "item" is too vague on its own in this repo; prefer **Library item** when referring to a server catalog entry. **Item metadata utils** is the specific name of the administrator-only server-wide metadata-management group.
- "catalog" is the app-level browsing surface for the current **Audiobookshelf server**; do not use it as a synonym for a single **Library**.
- "folder" is overloaded; use **Library folder** for a server-reported folder choice inside a **Library**, and do not shorten it to just "folder" when catalog placement matters.
- "session" is overloaded; use **Listening session** for historical playback records and **Open session** for active server-tracked playback, where the server may hold many concurrent sessions and a user may have more than one.
- "schedule" is overloaded; use **Podcast auto-download schedule** for recurring podcast downloads and say backup schedule explicitly when discussing server backups.
- "RSS feed" is overloaded; use **Podcast source feed** for upstream podcast ingestion and **Generated RSS feed** for the public Audiobookshelf-managed feed exposed to external clients.
- "current playback" and **Open session** are distinct; **Current playback** is local player state inside ShelfDroid, while an **Open session** is server-tracked.
- "track", "chapter", and "episode" are distinct; a **Track** is a file unit for books, a **Chapter** is a navigation segment in a book, and an **Episode** belongs to a podcast.
- "progress" is overloaded; use **Progress** for completion state and **Progress recency** for the last update used to order home-screen items.
- "settings" is overloaded; use **Email settings** for SMTP and send-to-device configuration, use **Notifications** in user-facing copy (and **Apprise notification settings** in developer-facing terminology) for server-side automation, and use **Server settings** for the broader Audiobookshelf server configuration surface.
- "notification settings" is overloaded; use **Notifications** for server-side automation in user-facing copy, use **Notification** for local media notification preferences, and avoid the bare phrase when the scope is unclear.
- "download" and **Library file** are not the same thing; a **Library file** exists on the server, while a **Download** is a local device copy or downloaded server artifact.
- "F-Droid release" is too vague in this repo; say **F-Droid main repository** when discussing the curated public catalog, and say **Reproducible release** when discussing release provenance.
- "Local login" and "login methods" are accurate for server capability modeling but should not appear in end-user login copy, accessibility text, or resource strings; show username/password fields directly or say "username and password" when explanation is needed.
