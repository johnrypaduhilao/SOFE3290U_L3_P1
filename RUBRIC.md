# Lab 3 Part 1 Rubric (draft)

> Draft for instructor review.

Lab 3 Part 1 is marked out of **10 points**. It is a group lab, in groups of 3.

## Where the 10 points come from

| Part | Points | Who gets it |
| --- | --- | --- |
| 6 screenshots in the report, 0.3 each | 1.8 | The group |
| 2 written answers in the report, 0.6 each | 1.2 | The group |
| AI-use record | 3 | The group |
| Live demo | 1 | The group |
| Each student's own answer to one question from the TA | 3 | Each student |
| **Total** | **10** | |

## Hard requirements

These two things must be handed in. **If either one is missing, the group gets 0 points for this lab.**

- **The AI-use record** (`AI-USE.md`), with everything it asks for (see "AI-use record" below).
- **The two written answers** in the report.

A written answer that is there but weak only loses its own points.

## Rules for every group

- The lab opens one week before your lab session and is finished by the end of your lab session.
- Marking is done in person during your lab session. **A student who is not there in person does not get a mark for this lab.**
- If you cannot attend the lab, tell any of the TAs before the lab session and give the reason. If it is an emergency, contact the instructor as soon as you can.
- The code is in a GitHub repository that is **public**, or **private with all three TAs added as collaborators**. Every group member has commits in it. Commits made after the lab session are not counted.
- The report is a **Google Doc**, shared with your TA as Editor. Every group member has edits in its version history.
- **A student with no commits or no edit history gets 0 points for this lab.**
- Everything stays running until your TA has seen your demo. Clean up after that.
- The report starts with a header (Google Docs link, GitHub link, student names, student IDs, date) and ends with a short summary of what each group member did and wrote.

## Screenshots (6 x 0.3 = 1.8 points)

The lab manual tells you which screenshot to take and when.

| Screenshot | Taken at | What it must show | Points |
| --- | --- | --- | --- |
| 1 | Checkpoint 2 | `kubectl get nodes` with every node `Ready` | 0.3 |
| 2 | Checkpoint 3 | `kubectl get service` with an external IP for `mysql-service`, and the login as `user` through that IP with the output of `show databases;` | 0.3 |
| 3 | Checkpoint 5 | The pod name before, the `kubectl delete pod` command, the different pod name after, and the `Table 'Readings.meterType' doesn't exist` error | 0.3 |
| 4 | Checkpoint 7 | The browser at `http://<external-ip>:8080` with the result `111 + 1010 = 10001` and your group's names and student IDs | 0.3 |
| 5 | Checkpoint 8 | Your two `kubectl apply -f` commands, and `kubectl get deployments,pods,services` with 2 pods `Running` and an external IP | 0.3 |
| 6 | Checkpoint 8 | The browser at your external IP with correct results for `*`, `&` and `\|`, each with your group's names and student IDs | 0.3 |

A screenshot earns its 0.3 when it shows what the table asks for. It earns 0 when:

- it is missing, or it does not show what the table asks for,
- it does not show the command and the prompt with your project ID (Cloud Shell screenshots) or the address bar (browser screenshots),
- it does not show your group's names, username or project where the table asks for them,
- it is edited, or copied from the manual or from another group.

Rules for the deployment (Screenshots 4 to 6):

- The address in the browser must be an external IP on port 8080. `localhost`, or a preview address from Cloud Shell, earns 0.
- The project ID in the prompt must be the same in all your Cloud Shell screenshots, and the same one that is in the image path in your deployment YAML file.
- For Screenshot 5, the deployment and the service must be created from your own YAML files with `kubectl apply -f`. Creating them with `kubectl create deployment` and `kubectl expose` earns 0 for this screenshot.
- For Screenshot 6, all three operators must be shown with correct results. If your Lab 2 design task is not finished, finish it first; the image only builds when its tests pass. Building the image with the tests removed, disabled or skipped earns 0 for Screenshots 5 and 6.

## Written answers (2 x 0.6 = 1.2 points)

| Written answer | Written at | Question |
| --- | --- | --- |
| 1 | Step 3 | Why did the first MySQL pod fail? Which command showed you the reason? Why did `kubectl set env` fix it, and why does the pod have a different name afterwards? (3 to 5 sentences) |
| 2 | Checkpoint 5 | What did Kubernetes do when you deleted the pod, and which part of the YAML file made it do that? Why did the service keep working with the same IP? Why is the table gone, and what would a real database deployment need so that the data survives? (3 to 5 sentences) |

| Level | Meaning | Points |
| --- | --- | --- |
| Done | Clear, to the point, and covers everything the question asks | 0.6 |
| Partly done | Not concise, or misses points from the question | 0.3 |
| Not yet | Not in your own words, or does not answer the question | 0 |
| Missing | The answer is not in the report (hard requirement) | **0 for the whole lab** |

Two groups with the same wording both receive **Not yet** for that answer.

## AI-use record (3 points)

Every group has a file called `AI-USE.md` at the top of its repository. It covers both the code and the report.

If no AI was used, the file says "No AI was used." and that earns the 3 points.

If AI was used, the file must have:

- the **AI statement** (which tools, who used them, what for, what the group checked or changed),
- a **public share link** for every AI conversation,
- a **screenshot of each skill** that was used.

| Level | Meaning | Points |
| --- | --- | --- |
| Done | Everything required is there, the links open, and the statement matches what is shared | 3 |
| Partly done | Everything required is there, but the statement is vague or does not fully match what is shared | 1.5 |
| Not uploaded | `AI-USE.md` is missing, or AI was used and the links or skill screenshots are missing | **0 for the whole lab** |

- If a tool cannot make a public link, screenshots of how it was used count instead.
- Honest disclosure never costs marks. Saying you used AI does not lower your mark.

## Live demo (1 point, 3 minutes at most)

- The group shows every checkpoint **running**. Each student shows the part they worked on.
- The group says what it learned and what problems it had.
- The report is not shown during the demo.
- Your TA may give you two binary numbers to try on your deployed calculator, or ask you to delete one of your two pods and show what happens.

| Level | Meaning | Points |
| --- | --- | --- |
| Done | Every checkpoint runs correctly, and the group says what it learned and what problems it had | 1 |
| Partly done | Some checkpoints do not run, or the group cannot say what it learned | 0.5 |
| Not yet | Nothing runs, or no demo | 0 |

## Question from your TA (3 points, each student)

After the demo, your TA asks each student **one question** about the group's YAML files, the Dockerfile or the commands you ran. Each student answers alone, in person, without notes and without help from the group.

| Level | Meaning | Points |
| --- | --- | --- |
| Done | Correct, clear and to the point | 3 |
| Partly done | Not concise, or misses points from the question | 1.5 |
| Not yet | No answer, or cannot explain the work | 0 |

This applies to everything your group submits, whether or not AI helped write it.

## GitHub repository

- It is **public**, or **private** with all three TAs added as collaborators:

| TA | GitHub username |
| --- | --- |
| TA 1 | `johnrychristian11` |
| TA 2 | `<TA 2 username>` |
| TA 3 | `<TA 3 username>` |

- It contains the `BinaryCalculatorWebapp` folder as you deployed it in Step 7 (your Lab 2 code, `pom.xml` and `Dockerfile`), your two YAML files, and `AI-USE.md` at the top. The `target` folder is left out, because Maven makes it again every time you build.
- The image path in your deployment YAML file must contain the same project ID as your screenshots.
- It must **not** contain `service_account.json`, a token or a password.
- Every group member has commits in it. Commits made after the lab session are not counted.
- The files must be the same files that appear in your report and that you show in your demo.

## TA record sheet

One row per group.

| Group | Date | S1 | S2 | S3 | S4 | S5 | S6 | W1 | W2 | Screenshots and answers (3) | AI record (3) | Demo (1) | Group points (7) | Feedback note |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| | | | | | | | | | | | | | | |

One row per student. A student's total is the group points plus their own answer. It is 0 if the student was not there in person (unless the instructor decided otherwise), has no commits, or has no edit history, or if a hard requirement (AI-use record, written answers) is missing.

| Group | Student | There in person | Has commits | Has edit history | Answer (3) | Total (10) |
| --- | --- | --- | --- | --- | --- | --- |
| | | | | | | |
| | | | | | | |
| | | | | | | |
