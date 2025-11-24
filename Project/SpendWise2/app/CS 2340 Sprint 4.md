# CS 2340 Sprint 4

**AI Chatbot Integration, In-App Reminders, Extra Credit Features**  
**Due Date:** See Canvas assignment

---

## Background

SpendWise: A Personal Finance & Budgeting App, designed to help users plan budgets and track day-to-day spending with a clean, student-friendly workflow.

---

## Tasks

For Sprint 4, finalize and enhance SpendWise by integrating AI functionality and ensuring full application stability:

- **AI-powered Chatbot** on the Chatbot screen (free API, personalized budgeting tips, FAQs, motivational advice).
- **In-app pop-up reminders** for missed expense logs or nearing budget limits.
- **UI polish** for consistency across screens.
- **Real-time synchronization** of budgets and expenses between personal and group accounts.
- **Thorough testing/debugging** for smooth navigation and reliable performance.
- Maintain **MVVM architecture** and clean, documented code.
- Optional **extra credit features**.

**Submission:** Video showcasing full app flow:  
`Login > Dashboard > Expense Log > Budgets > Group Savings > Chatbot > Logout`

---

## Pre-Sprint Agreement

- Submit itemized list of tasks assigned to individuals.
- Attach screenshot of project management tool (Agile workflow).
- Ensure fair work distribution.

---

## Design Deliverables

### GRASP Principles Write-Up
- Identify/document examples of GRASP principles (Controller, Information Expert, Low Coupling, etc.).
- Screenshots + 3–4 sentence explanations.
- Number of examples = team members ÷ 2 (rounded up).
- Revise previous code if needed.

### Design Pattern Evidence
- Submit screenshots of **2 new design patterns** used in Sprint 4.
- Provide a paragraph explanation for each.

### Code Smells Evidence
- Showcase code smells detected by SonarQube (equal to team members).
- Screenshots of fixes + explanation of issue and resolution.

---

## Implementation

### A) AI Chatbot Integration
- Integrate with free AI API (e.g., Ollama).
- Provide budgeting tips + financial FAQs.
- Maintain MVVM separation (API calls in ViewModels).
- Handle empty/error states gracefully.
- Real-time updates via LiveData/observable streams.
- Expand into AI Financial Advisor with contextual insights.
- Store conversation summaries in Database.
- Support custom commands (e.g., "summarize my spending this week").
- Generate unique chat titles via AI API.
- Enable referencing of previous conversations with pop-up selection.
- Encapsulate all DB + API logic in ViewModel layer.

**UI/UX Behavior:**
- Scrollable chat interface with bubbles, timestamps, input bar.
- Placeholder/error messages when API fails.
- Store minimal message history per session in DB.

---

### B) In-App Pop-Up Reminders

#### 1. Missed Expense Log Detection
- On login, check last expense date.
- Reminder: "It's been X days since your last expense!"
- Pop-up leads to Expense Log page.
- Dismissible, consistent, non-intrusive.

#### 2. Budget Limit Warnings
- Trigger at 80–90% of budget usage.
- Show progress info (e.g., "You've reached 85% of your Entertainment budget").
- Notification queue: one pop-up at a time.

#### 3. Validation & Design
- Prevent null/repeated alerts.
- Maintain visual consistency with app theme.
- Handle multiple pop-ups without overlap.

---

### C) Final Integration, Testing, and Architecture

#### 1. End-to-End Integration & Testing
- Verify seamless flow across all screens.
- Confirm real-time DB synchronization.

#### 2. UI/UX Polish
- Consistent headers, spacing, fonts, button styles.
- Standardized chart colors/legends.
- Refined empty state messages.
- Responsive layouts across devices.

#### 3. Bugs & Error Fixing
- Fix crashes, mismatches, chart errors.
- Handle invalid inputs, DB failures, missing fields.
- Handle network issues gracefully.

#### 4. Architecture & Best Practices
- Remove unused code/comments.
- Maintain Java + MVVM structure.
- Document all new/modified methods.

---

## Scenarios

### Scenario 1: Rahul's Personal Finance Journey
1. Register/login → empty state visuals.
2. Create 3 budgets → stored in DB.
3. Log 3 expenses → DB linked to budgets.
4. Dashboard shows real-time charts.
5. Calendar selector updates charts.
6. Spend 90% of budget → pop-up warning.
7. Chatbot provides saving tips.
8. Create group savings challenge with Vignesh.
9. Log contribution → real-time updates.
10. Logout → clean session transition.

### Scenario 2: Vignesh's Collaborative & Personal Tracking
1. Login → inactivity pop-up.
2. Dashboard shows real-time visualizations.
3. Accept/decline group challenges → DB updates.
4. Log contribution → progress updates for both users.
5. Create weekly Transportation budget + expense.
6. Dashboard updates.
7. Chatbot interaction.
8. Logout/login → group challenge reflected in Rahul’s account.
9. All updates real-time, no app restart.

---

## Extra Credit [30 points]

### Features [15 points]
1. **Dark Mode Toggle [5 pts]**
    - Toggle Light/Dark mode.
    - Persist via SharedPreferences + DB.
    - Reset on logout.
    - Dynamic UI adaptation.

2. **User Profile [10 pts]**
    - View/manage personal info.
    - Display email + statistics.
    - Upload profile picture (Firebase Storage).
    - Friends system (add/remove mutual connections).
    - Consistent theming.

### Individual Component [15 points]
1. **Website Deployment on GitHub Pages [5 pts]**
    - Showcase project with intro, design, UI tour, functionality video, reflections, contributors.

2. **LinkedIn Learning Article [7 pts]**
    - Reflect on concept/skill learned.
    - Explain application in SpendWise.
    - Publish publicly with screenshots/code snippets.

3. **LinkedIn Showcase Post [3 pts]**
    - Share project journey + contributions.
    - Include GitHub Pages + demo video links.
    - Tag teammates/mentors.

---

## Testing Requirements
- 2 unit tests per team member.
- Focus on Sprint 4 features (Chatbot, Pop-ups).
- Validate parsing, error handling, reminders, dismissible behavior.
- Use JUnit 4 (no UI mocking).

---

## Code Review
- Complete Code Review assignment.
- Valid PRs: 15–300 changes.
- Clear commit messages + PR comments.

---

## CheckStyle
- Compliance required (refer to Sprint 1 setup).

---

## Sprint Tagging
- Use `git tag` to mark commits.
- Push tags with `git push origin --tags`.
- Demo requires checkout of tagged commit.
- Late tags = -5 points/day.

---

## Submission
- Demo video (≤ 20 min) showcasing:
    - Sprint 4 features
    - End-to-end flow (Scenarios 1 & 2)
    - Extra credit features
    - Unit tests
    - CheckStyle compliance
- Upload design deliverables PDF.
- Provide GitHub repo link (private, TA access).
- Submit video link via Canvas comment.

---

## Academic Integrity
- Follow course policy on AI tool usage.
- Misuse = academic misconduct → OSI referral.

---