# StudyStreak — User Guide

What the app is for, who it's for, and exactly how to use every screen.
Five minutes from "first install" to "you're using it productively".

---

## 1. What is StudyStreak?

**StudyStreak is a personal tracker for the coding problems you solve —
LeetCode, GeeksforGeeks, Codeforces, anywhere — that uses spaced
repetition to make sure you actually remember them.**

You log a problem once after solving it. The app schedules when to
revisit it (tomorrow, then 3 days later, then a week, then a month...).
Every time you re-attempt it, you grade yourself "Easy / Hard / Failed"
and the schedule adapts: easy problems drift further out, failed ones
snap back to tomorrow.

Over months you build a personal review queue that keeps DSA patterns
*active* in your head — so when an interviewer asks "have you seen
something like this?", you actually have.

### What it isn't

- A platform that hosts coding problems (use LeetCode for that)
- An online judge or compiler
- A social leaderboard
- A cloud-synced productivity tool that needs an account

### What it is

- A private, offline log of problems you've personally solved
- A spaced-repetition scheduler tuned for DSA learning
- A streak / stats dashboard so you can see the curve
- A daily-goal nudge so you keep the habit going

---

## 2. Who is it for?

You'll get value out of StudyStreak if any of these are true:

- You're prepping for **technical interviews** at a tech company —
  Amazon, Google, Microsoft, anywhere — and you've started forgetting
  problems you solved a month ago.
- You do **competitive programming** on Codeforces / CodeChef and want
  to keep the patterns from your last contest fresh.
- You're learning DSA from scratch (NeetCode 150, Striver SDE Sheet,
  Blind 75) and want a structured review loop, not just a "done"
  checkbox.
- You like the **idea of Anki** but didn't enjoy mapping coding
  problems into question/answer cards.

You won't get value out of it if you:
- Want a problem-of-the-day feed (this app has no curated content —
  *you* are the curator)
- Want collaboration / shared lists with friends
- Need cloud sync between devices (intentionally absent)

---

## 3. Core concept: spaced repetition in 60 seconds

```
Day 0:  You solve "Two Sum" the first time. App schedules review for tomorrow.
Day 1:  You re-attempt. You found it Hard. App pushes the next review to day 4.
Day 4:  You re-attempt. Easy. Next review at day 12.
Day 12: Easy again. Next review at day 33.
Day 33: Failed (you forgot). Schedule resets to tomorrow.
Day 34: You re-attempt. Hard. Next review in ~3 days.
...
```

The intervals get longer the more you keep getting it right, and snap
back if you fail. That's it. The app does the math for you — you just
say "easy / hard / failed" each time.

---

## 4. Getting started (first 60 seconds)

### Install

Either:
- **From source:** `./gradlew installDebug` from the project root with
  a device / emulator connected, or
- **APK:** install the `app-debug.apk` produced by
  `./gradlew assembleDebug` (`Settings > Security > Install unknown apps`).

### First launch

1. The app opens straight to **Home**. The streak is `0`, the lists
   are empty, and the FAB at the bottom-right says **+ Add problem**.
2. *(Android 13+ only)* Allow notifications when prompted — they're
   used for the daily goal reminders. You can decline; the app still
   works.
3. (Optional) Open **Settings** (gear icon, top-right of Home) to set a
   daily goal and adjust the reminder times.

That's it. Now solve a problem somewhere and come back to log it.

---

## 5. The five screens — full walkthrough

### 5.1 Home

This is the landing screen.

**Hero header**
- A streak chip showing your **current streak** (consecutive days
  you've logged at least one attempt) and your **longest** ever.
- A gear icon -> **Settings**.

**Two stat tiles (overlap the hero base)**
- **Due today** — how many problems are scheduled for review today.
  *Tap this tile to jump straight to the Reviews tab.*
- **Total solved** — every problem you've ever logged.

**Search box**
- Type a title or topic to filter the list. Search is debounced
  (waits ~220ms after you stop typing) and matches *both* `title` and
  `topic`.

**Your problems list**
- Each row shows title, topic, platform, difficulty, and a relative
  due-date ("Due in 3 days", "Overdue 2 days", "Due today").
- **Tap a row** -> opens the **Problem detail** screen.
- **Long-press a row** -> small popup with **Edit** / **Delete** (with
  confirmation).

**Floating + button (bottom-right)**
- Opens the **Add problem** screen.

### 5.2 Add / Edit a problem

Same screen, two modes — the toolbar title and the "Save" button text
swap depending on whether you're editing an existing problem or
creating a new one.

**Required fields**
- **Title** — anything that helps you recognise it ("Two Sum",
  "Codeforces R 800 D", "Binary tree level order").
- **Topic** — your bucketing concept ("Arrays", "DP", "Graphs",
  "Sliding window"). Used by the Stats screen's pie chart, so be
  consistent.

**Optional fields**
- **Link** — paste the URL to the original problem. The detail screen
  will show an **Open problem** button that launches it in your browser.
- **Companies** — comma-separated tags ("Amazon, Google, Meta").
- **Notes** — your approach, edge cases, the trick that unlocked it.

**Selectors**
- **Platform** — chips: LeetCode / GFG / Codeforces / HackerRank /
  CodeChef / Other (default LeetCode).
- **Difficulty** — Easy / Medium / Hard chips (default Medium).

**Save**
- Tap **Save problem** (or **Save changes** in edit mode).
- A snackbar confirms and you go back to where you came from.
- A **new** problem auto-creates an attempt record dated *now* and
  schedules the next review for **tomorrow**.

### 5.3 Reviews

The list of every problem whose `nextReviewAt` has already passed —
i.e. everything you should re-attempt today (or earlier).

**Each row has three buttons**

| Button | Meaning | What happens |
|--------|---------|--------------|
| **Failed**  | "I couldn't solve it / forgot the approach"     | Interval resets to **1 day**. Ease factor decreases by 0.20 (floor 1.3). Per-problem streak resets to 0. |
| **Hard**    | "I solved it but it took real effort"            | Interval grows by the current ease factor. Streak `+1`. |
| **Easy**    | "I remembered it instantly / breezed through it" | Ease factor `+0.15`. Interval grows by the new ease. Streak `+1`. |

A snackbar confirms each action. The row leaves the list immediately.

**When the list is empty** you see "All caught up!" with a friendly
explanation that new problems show up here a day after you add them —
that's the SR system working.

### 5.4 Stats

Your progress at a glance.

- **Total / Easy / Medium / Hard** counters at the top.
- **Current streak / Longest streak** numbers.
- **Topic pie chart** — donut showing how your problems split across
  topics. Tap a slice to highlight it. (Empty until you've logged a
  few problems.)
- **30-day activity bar chart** — number of attempts per day for the
  last 30 days. Vertical gradient (lilac -> indigo) for visual punch.

### 5.5 Problem detail

Opens when you tap a row on Home. Shows:

- Title + chip group (difficulty / topic / platform).
- **Open problem** button (only visible if you saved a URL).
- **Spaced repetition** card — interval (days), ease factor (a number
  like 2.65), correct streak, total attempts, and three dates: first
  solved, last reviewed, *next review* (in brand colour, with the
  relative "Due in N days" text).
- **Companies** card — your saved tags or "No company tags".
- **Notes** card — your saved notes or "No notes yet".

**Toolbar menu** (top-right kebab) has:
- **Edit** -> reopens the Add screen pre-filled with this problem's
  data.
- **Delete** -> confirmation dialog, then removes the problem and its
  attempt history (foreign-key cascade).

### 5.6 Settings

Three cards.

**Daily goal**
- Master switch (turn it on/off).
- Slider 1-20 problems per day.
- The number you set drives both notifications and the in-app sense of
  "am I behind today?".

**Reminders**
- **Morning nudge** — daily 9 AM notification of today's goal and any
  pending reviews. Default *on*.
- **Evening catch-up** — quiet 8 PM nudge if you're behind on the
  goal. Default *on*.

Both can be toggled independently. Toggling them off cancels the
notification at delivery time — the workers still run, but they
return early without posting.

**About**
- Short blurb explaining the app runs entirely on your device.

---

## 6. Real-world use cases

### 6.1 The interview prepper

> "I'm interviewing at Amazon in 6 weeks. I'm doing 2-3 LeetCode
> problems a day from the SDE Sheet."

- **Daily goal:** 3 / day.
- **Workflow:** every problem you solve, log it the same day. Tag the
  topic ("Arrays", "DP", etc.). Use the notes field to write your
  one-line takeaway.
- **Day 7 onwards:** the Reviews tab starts filling up with what you
  solved last week. Burn through the queue at the start of every
  session — it'll typically take 10-15 minutes.
- **Stats tab:** check the topic pie weekly to make sure you're not
  over-indexing on Arrays and ignoring Trees.

### 6.2 The competitive programmer

> "I'm 1600-rated on Codeforces. I want to keep the constructive /
> greedy patterns from my last contest fresh."

- **Daily goal:** off (your contests are 2-3x a week, not daily).
- **Workflow:** after every contest, log the problems you actually
  solved (not the ones you peeked at the editorial for). Mark them as
  "Codeforces" platform.
- **Reviews:** every Saturday morning, blow through the queue. Hit
  "Easy" only if you can re-derive the trick without looking at notes.
- **Tip:** put the *invariant or insight* in the notes field, not the
  full solution. ("Sort by `a-b`, take the smallest k" is better than
  100 lines of code.)

### 6.3 The DSA learner

> "I'm working through NeetCode 150. I've never done DSA before."

- **Daily goal:** 2 / day to start, ramp to 3.
- **Workflow:** solve a problem, log it the same evening. Topic is
  always the NeetCode bucket name ("Arrays & Hashing", "Two Pointers",
  "Sliding Window", ...). Notes: write the *pattern*, not the code.
- **The first month is the hardest** — you'll see Reviews fill up
  faster than you can drain it. That's normal; lean into the "Failed"
  button when you're not sure. The interval reset is *the* learning
  signal.
- **At day 30:** the Stats topic pie shows you exactly where the
  weak spots are.

### 6.4 The "I solved a hundred problems but forgot all of them" rescuer

> "I did 100+ LeetCode problems in 2024 and now in 2026 I'm
> blanking on most of them."

- **One-time bulk import day:** sit down for an hour, list every
  problem you remember solving, log them all *on the same day* with
  Difficulty / Topic guesses. Don't fuss — the data is more useful
  than the perfect data.
- **Tomorrow:** the Reviews tab will have ~100 entries. Take it 10-15
  per day for a week. Almost everything will be a "Failed" — that's
  fine and expected.
- **Two weeks later:** you'll have ~30 problems with growing
  intervals (the ones you actually re-internalised) and a tighter
  list of true gaps to focus on.

---

## 7. Tips, tricks and gotchas

### 7.1 Be consistent with topics
The topic pie chart is only as useful as your tagging. Pick a vocabulary
("Arrays", "Strings", "Hashmap", "DP", "Graphs", "Trees", "Heap",
"Sliding window", "Two pointer", "Greedy", "Backtracking", "Bit
manipulation") and stick to it.

### 7.2 Don't over-edit history
Once a problem has a few attempts on it, resist the urge to "redo" it
by deleting and re-adding. Editing changes the metadata; the SR fields
stay intact and *that's the right design*.

### 7.3 "Failed" isn't a moral judgment
The button is there to reset the schedule. If you couldn't re-derive
the approach in a reasonable time, hit "Failed" — the next-day reset
is exactly the cure. Hitting "Easy" on a problem you actually
struggled with cheats yourself.

### 7.4 The streak counts *days with at least one attempt*, not days you logged a new problem
A pure-review day (you only swiped through the Reviews tab) still
extends your streak. The system rewards engagement, not volume.

### 7.5 The streak holds until the *end* of yesterday
You don't lose your streak the second the clock hits midnight. The
calculator anchors on "today, or yesterday if today is empty" so
you've got a forgiving evening window.

### 7.6 Backups
The app uses SQLite and Android's Auto-Backup is on
(`allowBackup="true"`). If you're worried about losing data, plug your
phone into a desktop and pull `/data/data/com.studystreak.app/databases/`
via `adb backup` — or wait for the planned CSV export feature.

### 7.7 Permission denied for notifications?
On Android 13+, if you missed the prompt, go to system **Settings >
Apps > StudyStreak > Notifications** and toggle them on. The reminders
will start working from the next scheduled run.

### 7.8 Reset everything
There's no in-app "wipe my data" button (a deliberate safety choice).
If you want to start over: system **Settings > Apps > StudyStreak >
Storage > Clear data**.

---

## 8. Frequently asked questions

**Q: Does the app need internet?**
A: No. There are no cloud calls, no analytics, no API keys. The
manifest doesn't even ask for the `INTERNET` permission. The only
network use is when you tap **Open problem** on a saved URL — that
launches your browser, which obviously needs the internet to load
LeetCode itself.

**Q: Will the app sync between my phone and tablet?**
A: No, by design. Each install has its own database. Cross-device
sync is on the roadmap as an opt-in CSV export / import.

**Q: Is the data secure?**
A: It lives in the app's private SQLite database, which on
non-rooted devices only your app can read. There's no third-party
SDK that gets a peek either.

**Q: Why is there no "code" field?**
A: The app deliberately doesn't store solution code. The whole
spaced-repetition idea is to remember the *pattern*, not to copy-paste
the solution. The notes field is for one or two sentences capturing
the trick.

**Q: How do I know what difficulty to pick if it's a Codeforces problem?**
A: Use a rule of thumb: 1000-1300 -> Easy, 1400-1800 -> Medium, 1900+ ->
Hard. The app's algorithm only uses the difficulty as metadata for
the Stats tab — it doesn't affect scheduling.

**Q: I solved the same problem multiple times before logging. What date should I use?**
A: Whatever date you log it on becomes `firstSolvedAt`. Don't worry
about it — what matters is the future schedule, which starts from
*now*.

**Q: Can I export my data?**
A: Not yet from the UI. CSV export / import is on the roadmap. Today,
the database file is at
`/data/data/com.studystreak.app/databases/studystreak.db` and is
accessible via `adb`.

**Q: Does it work on tablets?**
A: Yes, the layouts use `match_parent` widths and centered glass cards
so they scale fine. They aren't *specifically* tablet-optimised
(no two-pane master/detail) — that's a future feature.

**Q: Dark mode?**
A: Follows your system setting. There's a full dark-mode palette
defined in `values-night/colors.xml`.

---

## 9. The 30-second pitch (steal this for explaining it to a friend)

> StudyStreak is a tiny Android app I built that solves a problem I
> kept hitting: I'd grind LeetCode for a month, feel ready, then
> forget half of it three weeks later. The app uses spaced repetition
> — same idea as Anki for vocabulary — but tuned for coding problems.
> Log a problem when you solve it, the app schedules a review for
> tomorrow, then 3 days later, then a week, then a month. You grade
> yourself "easy / hard / failed" each time and the schedule adapts.
> It's offline-only, no accounts, ~2,600 lines of Java with a
> Material 3 UI. I use it daily.
