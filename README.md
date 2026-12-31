# Lab 3 Part 1: Deploying with Docker and Google Kubernetes Engine

In Lab 2 you built the **BinaryCalculatorWebapp** and ran it on your own computer. In this lab you put it on the internet. You will pack the application into a **Docker image**, then run that image on **Google Cloud** using **Kubernetes**.

Part 2 of this lab (Jenkins) continues from where this part ends.

## Table of Contents
- [Objectives](#objectives)
- [What you need](#what-you-need)
- [The ideas in this lab](#the-ideas-in-this-lab)
- [Step 1: Create a Google Cloud account](#step-1-create-a-google-cloud-account)
- [Step 2: Create a Kubernetes cluster](#step-2-create-a-kubernetes-cluster)
- [Step 3: Deploy MySQL with commands](#step-3-deploy-mysql-with-commands)
- [Step 4: Deploy MySQL with YAML files](#step-4-deploy-mysql-with-yaml-files)
- [Step 5: Build a Docker image of the web application](#step-5-build-a-docker-image-of-the-web-application)
- [Step 6: Deploy the web application](#step-6-deploy-the-web-application)
- [Step 7: Design task](#step-7-design-task)
- [Step 8: Clean up](#step-8-clean-up)
- [Deliverables](#deliverables)
- [Troubleshooting](#troubleshooting)

## Objectives
1. Get familiar with Docker and Kubernetes.
2. Use Google Cloud Platform (GCP).
3. Deploy a Maven web application on Google Kubernetes Engine (GKE).

## What you need

| Tool | Version used in this manual |
| --- | --- |
| A Google account with the Google Cloud free trial | See Step 1 |
| Google Cloud Shell | Runs in your browser, nothing to install |
| Kubernetes | Whatever GKE installs (1.3x) |
| MySQL Docker image | `mysql:8.4` |
| Java, Maven, Spring Boot | JDK 25, Maven 3.9, Spring Boot 4.2.0 (all inside the Docker image) |
| Your finished Lab 2 project | Needed in Step 7 |

**You do not install anything on your own computer for this lab.** Every command is typed in **Cloud Shell**, a Linux terminal that Google gives you inside the browser. It already has `gcloud`, `kubectl`, `docker`, `git` and a MySQL client.

**About the sample outputs.** The outputs shown in this manual are examples. Your names, IDs, addresses and times will be different, and you may see more or fewer lines. Do not match the text line by line. Look for the sign that the step worked, which the step tells you (for example `Running`, `Ready` or an external IP).

Each step ends with a **Checkpoint**. Your TA looks at these during the lab session to follow your progress. The marking is described in [RUBRIC.md](RUBRIC.md).

### Group work
By this lab you already have your group. You do this lab with the same group.

* The lab opens **one week before your lab session**. Work on it with your group during that week and finish it by the end of your lab session.
* Marking is done in person during your lab session. **A student who is not there in person does not get a mark for this lab.**
* If you cannot attend the lab, tell any of the TAs before the lab session and give the reason. If it is an emergency, contact the instructor as soon as you can.
* Your code goes in a GitHub repository. It is either **public**, or **private with all three TAs added as collaborators** (see [Deliverables](#deliverables)). Everyone in the group must have commits in it. Commits made after the lab session are not counted.
* Your report is a **Google Doc**. Everyone in the group must have edits in its version history.
* Use one Google Cloud account and one project for the whole lab, so the project ID is the same in every screenshot.
* Keep everything running until your TA has seen your demo. Clean up after that.

In this manual, "you" and "your" mean your group, unless it says "each student".

### Start your report now
Create one Google Doc for the group **before Step 1**. Share it with every group member and with your TA as **Editor**, so your TA can see the version history.

Start the document with this header:

| Header line | What to put |
| --- | --- |
| Google Docs link | The link to this document |
| GitHub link | The link to your repository |
| Student names | Everyone in the group |
| Student IDs | Everyone in the group |
| Date | The date of your lab session |

Under some checkpoints you will see a box that begins with **Add to your report before you continue**. It lists the screenshots to take and anything to write at that point. Do what the box says **before moving to the next step**. Later steps change what you see on screen, so you cannot easily go back.

Rules for every screenshot:
* It must be your own screen, not a copy from this manual or from another group.
* Terminal screenshots must show the command you typed and the Cloud Shell prompt in front of it. The prompt contains your project ID, for example `yourname@cloudshell:~ (your-project-id)$`.
* Browser screenshots must show the address bar.
* Put each screenshot under a heading with its number, for example "Screenshot 2".

The 6 screenshots (0.3 each) and the 2 written answers (0.6 each) are worth 3 of the 10 points. The rest come from your AI-use record (3), your live demo (1) and each student's own answer to one question from your TA (3). The details are in [RUBRIC.md](RUBRIC.md).

### About cost
This lab uses the Google Cloud **free trial**. Google asks for a credit card to check that you are a real person, but you are not billed during the trial. The cluster you create in Step 2 uses up your free credit for as long as it exists, even when you are not working. **Do Step 8 (Clean up) when you are finished.**

## The ideas in this lab
Read this once before you start. You will meet every one of these words in the steps.

| Word | What it means |
| --- | --- |
| **Docker image** | A package that contains a program and everything it needs to run (for our application: Java and the war file). An image is a file; it does not run by itself. |
| **Container** | A running copy of an image. You can start many containers from one image. |
| **Dockerfile** | A text file with the steps to build an image. |
| **Registry** | A place on the internet where images are stored, so other computers can download ("pull") them. Docker Hub is a public one. **Artifact Registry** is your private one on Google Cloud. |
| **Kubernetes** | A system that runs containers on a group of computers and keeps them running. |
| **Cluster** | The group of computers that Kubernetes manages. |
| **Node** | One computer (here, a virtual machine) in the cluster. |
| **Pod** | The smallest thing Kubernetes runs: one container (sometimes a few) with its own internal IP address. |
| **Deployment** | An instruction to Kubernetes: "keep this many pods of this image running". If a pod dies, the deployment starts a new one. |
| **Service** | A fixed address in front of the pods. A service of type **LoadBalancer** gets an external IP address, so the pods can be reached from the internet. |
| **kubectl** | The command line tool you use to talk to Kubernetes. |
| **GKE** | Google Kubernetes Engine: Google creates and manages the cluster for you. |

If you prefer a video introduction, watch [Docker terminologies](https://youtu.be/rOTqprHv1YE) and [Kubernetes and its components](https://youtu.be/cC46cg5FFAM).

## Step 1: Create a Google Cloud account
> **One account per group.** Only one group member creates the Google Cloud account, and the whole group uses that one account and its one project for the whole lab. Do not create one each.

1. Use a personal Google (Gmail) account that has never used the Google Cloud free trial. Creating a new Gmail account for this course is the easiest way. **Do not use your university email address.**
2. Go to [cloud.google.com/free](https://cloud.google.com/free). Check, in the top right corner, that you are signed in with the correct account. Click **Get started for free**.
3. Fill in your account information and accept the terms of service.
4. Enter your personal and credit card information. Google uses it to check that you are a real person. This gives you a free trial with $300 of credit for 90 days. **You are not billed unless you choose to upgrade to a paid account.** Details are on Google's [free trial page](https://docs.cloud.google.com/free).
5. Finish any remaining questions. You can skip the offers.
6. You arrive at the **Google Cloud console**. Find these three things:
    * **The project picker**, at the top of the page next to the Google Cloud logo. A project called **My First Project** was created for you. Everything you create in this lab belongs to this project. Click the picker to see the **project ID** (it looks like `my-first-project-123456` or a few random words and a number).
    * **The search bar**, in the middle of the top bar. You can type the name of any service into it.
    * **The Cloud Shell button**, in the top right corner (an icon that looks like `>_`). Click it. A terminal opens at the bottom of the page. If it asks you to authorize, click **Authorize**.
7. In Cloud Shell, check that the terminal is using your project:
    ```sh
    gcloud config get-value project
    ```
    It prints your project ID. The same ID is in brackets in the prompt. If it prints `(unset)`, run this with your own project ID:
    ```sh
    gcloud config set project <your-project-id>
    ```

Things to know about Cloud Shell:

* Files in your home folder (`~`) are kept between sessions.
* The session closes after about 40 minutes without activity. Reopen it with the same button. **Variables you set with `NAME=value` are gone after that**, so the manual tells you when to set them again.
* The **Open Editor** button above the terminal opens a text editor for your files. **Open Terminal** brings you back. In some versions of Cloud Shell the button is called **Close Editor** instead.
* The **three-dot menu** above the terminal has **Upload** and **Download**, to move files between your computer and Cloud Shell.

> **Checkpoint 1:** Cloud Shell is open and `gcloud config get-value project` prints your project ID.

## Step 2: Create a Kubernetes cluster
1. Turn on the two Google Cloud services this lab uses. It takes about a minute.
    ```sh
    gcloud services enable container.googleapis.com artifactregistry.googleapis.com
    ```
2. Set the default zone (the data centre where your cluster will live):
    ```sh
    gcloud config set compute/zone us-central1-a
    ```
3. Create a cluster called **sofe3290u** with three nodes. Copy all five lines together. This takes 5 to 10 minutes.
    ```sh
    gcloud container clusters create sofe3290u \
      --num-nodes=3 \
      --disk-size=50 \
      --machine-type=e2-medium \
      --zone=us-central1-a
    ```
    What the parts mean:

    | Part | Meaning |
    | --- | --- |
    | `sofe3290u` | The name of the cluster |
    | `--num-nodes=3` | Three virtual machines |
    | `--disk-size=50` | Each one has a 50 GB disk |
    | `--machine-type=e2-medium` | Each one has 2 virtual CPUs and 4 GB of memory |
    | `--zone=us-central1-a` | Where the machines are |

    If you get an error saying there are not enough resources, use another zone (for example `us-east1-b`) in steps 2 and 3, or use `--num-nodes=2`.
4. Check the cluster:
    ```sh
    kubectl get nodes
    ```
    You should see three lines, one per node, each with `Ready` in the STATUS column.

> **Checkpoint 2:** `kubectl get nodes` lists your nodes and all of them are `Ready`.
>
> **Add to your report before you continue (Checkpoint 2):**
> - **Screenshot 1:** Cloud Shell showing `kubectl get nodes` with all nodes `Ready`.

## Step 3: Deploy MySQL with commands
Before deploying your own application, you practise with an image that already exists: the MySQL database server. Docker Hub has an official image for it called `mysql`.

### Create the deployment
1. Ask Kubernetes to run one pod from the image `mysql:8.4`:
    ```sh
    kubectl create deployment mysql-deployment --image=mysql:8.4 --port=3306
    ```
    * `mysql-deployment` is the name you give the deployment.
    * `--image=mysql:8.4` is the image and its version (the part after the colon is called the **tag**).
    * `--port=3306` is the port the program inside the container listens on. 3306 is the usual MySQL port.
2. Look at the deployment and its pod. Wait about 30 seconds first.
    ```sh
    kubectl get deployments
    kubectl get pods
    ```
    **The pod is expected to fail.** Instead of `Running`, the STATUS column shows `Error` or `CrashLoopBackOff`, and the number under RESTARTS keeps going up:
    ```text
    NAME               READY   UP-TO-DATE   AVAILABLE   AGE
    mysql-deployment   0/1     1            0           26s

    NAME                                READY   STATUS             RESTARTS      AGE
    mysql-deployment-76dbd748b5-hn7pk   0/1     CrashLoopBackOff   4 (23s ago)   90s
    ```
    `CrashLoopBackOff` means: the container starts, stops with an error, Kubernetes starts it again, and it stops again.

    **Tip:** add `--watch` to a `get` command to keep it on screen and see changes as they happen, for example `kubectl get pods --watch`. Press **Ctrl+C** to stop watching.

### Find out why it fails
3. The first place to look when a pod does not work is its log, which is everything the program in the container printed. Copy the pod name from the output of `kubectl get pods` (yours will be different) and run:
    ```sh
    kubectl logs <pod-name>
    ```
    The last lines explain the problem:
    ```text
    [ERROR] [Entrypoint]: Database is uninitialized and password option is not specified
        You need to specify one of the following as an environment variable:
        - MYSQL_ROOT_PASSWORD
        - MYSQL_ALLOW_EMPTY_PASSWORD
        - MYSQL_RANDOM_ROOT_PASSWORD
    ```
    The image refuses to start a database without being told what to do about the administrator ("root") password. Images are configured through **environment variables**, and we did not give any.

### Fix it
4. Give the deployment the environment variable that asks for a random root password:
    ```sh
    kubectl set env deployment/mysql-deployment MYSQL_RANDOM_ROOT_PASSWORD=yes
    ```
    Changing a deployment makes Kubernetes replace the old pod with a new one that has the new setting.
5. Wait about 30 seconds and check again:
    ```sh
    kubectl get deployments
    kubectl get pods
    ```
    Example output (the pod has a new name, because it is a new pod; your names and times will differ):
    ```text
    NAME               READY   UP-TO-DATE   AVAILABLE   AGE
    mysql-deployment   1/1     1            1           2m17s

    NAME                               READY   STATUS    RESTARTS   AGE
    mysql-deployment-f87787969-45h7d   1/1     Running   0          40s
    ```

    > **Write in your report before you continue:**
    > - **Written answer 1 (3 to 5 sentences, in your own words):** Why did the first MySQL pod fail? Which command showed you the reason? Why did `kubectl set env` fix it, and why does the pod have a different name afterwards?

### Use the database
6. The random password was printed in the log of the **new** pod. Find it (use the new pod name):
    ```sh
    kubectl logs <pod-name> | grep GENERATED
    ```
    ```text
    [Note] [Entrypoint]: GENERATED ROOT PASSWORD: jbzCGYxTINCfPWtzog5idXaAyCElmkRj
    ```
7. Open the MySQL command line **inside the pod**:
    ```sh
    kubectl exec -it <pod-name> -- mysql -uroot -p
    ```
    `kubectl exec` runs a command inside a pod. `-it` makes it interactive, so you can type. Everything after `--` is the command to run: `mysql`, with the user `root` (`-u`, with no space before the name) and a password prompt (`-p`). Paste the generated password and press Enter. **Nothing appears on screen while you type or paste a password.** That is normal.

    You are now at a `mysql>` prompt.

    > **Tip:** copy only the text after `GENERATED ROOT PASSWORD: `, with no space before or after it, and paste it once. Nothing shows on screen while you paste; that is normal. If you see `Access denied`, the login failed and you are still in Cloud Shell, not in MySQL. Run the `kubectl exec` command again and paste the password again. Do not go on to step 8 until you see the `mysql>` prompt.
8. Change the root password to one of your choice:
    ```sql
    ALTER USER 'root'@'localhost' IDENTIFIED BY '<new-password>';
    ```
9. Look at the databases that exist:
    ```sql
    show databases;
    ```
    ```text
    +--------------------+
    | Database           |
    +--------------------+
    | information_schema |
    | mysql              |
    | performance_schema |
    | sys                |
    +--------------------+
    ```
10. Create a user called **user** with the password **sofe3290u**, allowed to connect from anywhere, with all permissions:
    ```sql
    CREATE USER 'user'@'%' IDENTIFIED BY 'sofe3290u';
    GRANT ALL PRIVILEGES ON *.* TO 'user'@'%' WITH GRANT OPTION;
    ```
11. Leave the MySQL command line:
    ```sql
    exit
    ```

### Give the deployment an address
12. At the moment the database can only be reached from inside the pod. Create a **service** of type LoadBalancer in front of the deployment:
    ```sh
    kubectl expose deployment mysql-deployment --type=LoadBalancer --name=mysql-service
    ```
13. Check the service. Repeat the command (or use `--watch`) until the EXTERNAL-IP column changes from `<pending>` to an IP address. It takes about a minute.
    ```sh
    kubectl get service
    ```
    ```text
    NAME            TYPE           CLUSTER-IP      EXTERNAL-IP     PORT(S)          AGE
    kubernetes      ClusterIP      10.43.0.1       <none>          443/TCP          8m56s
    mysql-service   LoadBalancer   10.43.130.186   34.123.45.67    3306:30779/TCP   60s
    ```
    Your IP addresses will be different.
14. Connect to the database from Cloud Shell, which is **outside** the cluster, using the external IP and the user you created. There is no space after `-u`, `-p` or `-h`.
    ```sh
    mysql -uuser -psofe3290u -h<external-ip>
    ```
    At the `mysql>` prompt, run `show databases;` and then `exit`.

> **Checkpoint 3:** `kubectl get service` shows an external IP for `mysql-service`, and you can log in to MySQL through that IP as `user`.
>
> **Add to your report before you continue (Checkpoint 3):**
> - **Screenshot 2:** Cloud Shell showing `kubectl get service` with the external IP, and the `mysql -uuser ...` login with the output of `show databases;`.
> - Check that **Written answer 1** from earlier in this step is already in your report.

15. Delete the deployment and the service. You will create them again in a better way in Step 4.
    ```sh
    kubectl delete deployment mysql-deployment
    kubectl delete service mysql-service
    ```

## Step 4: Deploy MySQL with YAML files
In Step 3 you typed several commands and fixed a mistake by hand. If you had to do it again next week, you would have to remember all of it. The usual way is to write down what you want in a **YAML file** and give the file to Kubernetes. The file can be saved, shared and reused.

1. Get the lab files into Cloud Shell:
    ```sh
    cd ~
    git clone <this repository's URL>
    ```
    This manual assumes the folder it creates is called `SOFE3290U_L3_P1`. If yours has a different name, use that name in the commands.
2. Read [MySQL/mysql-deploy.yaml](MySQL/mysql-deploy.yaml). It describes the same deployment as Step 3, with the settings that were missing:
    ```yaml
    apiVersion: apps/v1
    kind: Deployment
    metadata:
      name: mysql-deployment
    spec:
      replicas: 1
      selector:
        matchLabels:
          app: mysql
      template:
        metadata:
          labels:
            app: mysql
        spec:
          containers:
            - name: mysql
              image: mysql:8.4
              env:
                - name: MYSQL_ROOT_PASSWORD
                  value: passwrd
                - name: MYSQL_USER
                  value: user
                - name: MYSQL_PASSWORD
                  value: sofe3290u
                - name: MYSQL_DATABASE
                  value: Readings
              ports:
                - containerPort: 3306
                  name: mysql
    ```
    How to read it:
    * **Indentation** (spaces at the start of a line) means "this belongs to the line above". YAML uses spaces, never tabs, and the number of spaces matters.
    * A **hyphen** starts an item in a list.
    * `apiVersion` and `kind` say what type of thing the file describes: a Deployment.
    * `metadata.name` is the name of the deployment.
    * `replicas: 1` means one pod.
    * `selector.matchLabels` and `template.metadata.labels` must have the same label (`app: mysql`). This is how the deployment knows which pods are its own.
    * `image: mysql:8.4` is the Docker image to run.
    * The `env` list sets the environment variables. This is what was missing in Step 3. Here they set the root password, create a user (**user** / **sofe3290u**) and create a database called **Readings**.
    * `containerPort: 3306` is the port the container listens on.
3. Create the deployment from the file:
    ```sh
    cd ~/SOFE3290U_L3_P1/MySQL
    kubectl create -f mysql-deploy.yaml
    ```
4. Read [MySQL/mysql-service.yaml](MySQL/mysql-service.yaml):
    ```yaml
    apiVersion: v1
    kind: Service
    metadata:
      name: mysql-service
    spec:
      type: LoadBalancer
      ports:
        - port: 3306
          targetPort: 3306
      selector:
        app: mysql
    ```
    * `port` is the port on the external IP. `targetPort` is the port on the pod.
    * `selector` says which pods the service sends traffic to: the ones with the label `app: mysql`.
5. Create the service from the file:
    ```sh
    kubectl create -f mysql-service.yaml
    ```
6. Check that the pod is `Running` and wait for the external IP:
    ```sh
    kubectl get deployment
    kubectl get pods
    kubectl get service
    ```
7. Connect with the external IP:
    ```sh
    mysql -uuser -psofe3290u -h<external-ip>
    ```
8. At the `mysql>` prompt, create a table in the Readings database, add three rows and read some of them back:
    ```sql
    use Readings;
    create table meterType( ID int, type varchar(50), cost float);
    insert into meterType values(1,'boston',100.5);
    insert into meterType values(2,'denver',120);
    insert into meterType values(3,'losang',155);
    select * from meterType where cost>=110;
    ```
    Expected output of the last line:
    ```text
    +------+--------+------+
    | ID   | type   | cost |
    +------+--------+------+
    |    2 | denver |  120 |
    |    3 | losang |  155 |
    +------+--------+------+
    ```
    Type `exit` to leave.

> **Checkpoint 4:** the `select` shows the two rows above, through the external IP of a deployment you created from YAML files.

### What happens when a pod dies?
9. Note the name of your pod, then delete the pod (not the deployment), and look again straight away:
    ```sh
    kubectl get pods
    kubectl delete pod <pod-name>
    kubectl get pods
    ```
    There is already a new pod with a different name. Nobody started it; the deployment did, because it was told to keep one pod running.
10. When the new pod is `Running` (about 30 seconds), connect again and look for your table:
    ```sh
    mysql -uuser -psofe3290u -h<external-ip>
    ```
    ```sql
    use Readings;
    select * from meterType;
    ```
    ```text
    ERROR 1146 (42S02): Table 'Readings.meterType' doesn't exist
    ```
    Type `exit` to leave.

> **Checkpoint 5:** after deleting the pod, a new pod is running and the table is gone.
>
> **Add to your report before you continue (Checkpoint 5):**
> - **Screenshot 3:** Cloud Shell showing the pod name before, the `kubectl delete pod` command, the new pod name after, and the `Table 'Readings.meterType' doesn't exist` error.
> - **Written answer 2 (3 to 5 sentences, in your own words):** What did Kubernetes do when you deleted the pod, and which part of the YAML file made it do that? The service kept working with the same IP: why? Why is the table gone, and what would a real database deployment need so that the data survives?

11. Delete the deployment and the service, using the same files:
    ```sh
    kubectl delete -f mysql-deploy.yaml
    kubectl delete -f mysql-service.yaml
    ```

## Step 5: Build a Docker image of the web application
Now you do the same with your own application. There is no ready-made image for it, so you build one.

The folder [BinaryCalculatorWebapp](BinaryCalculatorWebapp) contains the web application from Lab 2 as it was before the design task (the calculator can only add).

1. Put your group's names on the application. Open the file in the Cloud Shell editor:
    ```sh
    cloudshell edit ~/SOFE3290U_L3_P1/BinaryCalculatorWebapp/src/main/java/com/ontariotechu/sofe3290U/BinaryController.java
    ```
    Find this line near the top, replace the text between the quotation marks with the full name and student ID of every group member, and save (Ctrl+S):
    ```java
    private static final String STUDENT = "Your Name, your student ID";
    ```
    Click **Open Terminal** (or **Close Editor**, if that is the button you see) to go back.
2. Read the [Dockerfile](BinaryCalculatorWebapp/Dockerfile) in the same folder. It has two parts, called stages:
    ```dockerfile
    # Stage 1: build the war file with Maven and JDK 25
    FROM maven:3.9-eclipse-temurin-25 AS build
    WORKDIR /app
    COPY pom.xml .
    COPY src ./src
    RUN mvn -B clean package

    # Stage 2: a small image that only runs the application
    FROM eclipse-temurin:25-jre
    COPY --from=build /app/target/BinaryCalculatorWebapp.war /app.war
    EXPOSE 8080
    ENTRYPOINT ["java", "-jar", "/app.war"]
    ```

    | Line | Meaning |
    | --- | --- |
    | `FROM maven:3.9-eclipse-temurin-25 AS build` | Start from an existing image that has Maven and JDK 25, and call this stage `build` |
    | `WORKDIR /app` | Work in the folder `/app` inside the image |
    | `COPY pom.xml .` and `COPY src ./src` | Copy your project files into the image |
    | `RUN mvn -B clean package` | Run the same build you ran in Lab 2. It runs the tests and creates the war file. If a test fails, no image is built. |
    | `FROM eclipse-temurin:25-jre` | Start again from a small image that has only what is needed to run Java programs |
    | `COPY --from=build ...` | Take the war file from the first stage. Maven and the source code are left behind. |
    | `EXPOSE 8080` | A note that the program listens on port 8080 |
    | `ENTRYPOINT [...]` | The command that runs when a container starts: `java -jar /app.war` |

    Why two stages? Cloud Shell has an older Java than this project needs, so the build is done inside a container that has the right one. It also keeps the final image small.
3. Check that Cloud Shell still knows your project. Look at the prompt: your project ID should be in brackets at the end, like `(<your-project-id>)`. If it is not there, Cloud Shell has restarted and forgotten the project. Set it again with your own project ID:
    ```sh
    gcloud config set project <your-project-id>
    ```
    Then create a place to store the image. In **Artifact Registry**, create a Docker repository called **sofe3290u**:
    ```sh
    gcloud artifacts repositories create sofe3290u \
      --repository-format=docker \
      --location=us-central1
    ```
4. Save the path of that repository in a variable, so you do not have to type it every time, and look at it:
    ```sh
    REPO_PATH=us-central1-docker.pkg.dev/$GOOGLE_CLOUD_PROJECT/sofe3290u
    echo $REPO_PATH
    ```
    It prints `us-central1-docker.pkg.dev/<your-project-id>/sofe3290u`. **If your Cloud Shell session restarts, run the `REPO_PATH=...` line again.**
5. Allow Docker in Cloud Shell to send images to that repository (answer `Y` if asked):
    ```sh
    gcloud auth configure-docker us-central1-docker.pkg.dev
    ```
6. Allow the nodes of your cluster to download images from the repository:
    ```sh
    PROJECT_NUMBER=$(gcloud projects describe $GOOGLE_CLOUD_PROJECT --format='value(projectNumber)')
    gcloud projects add-iam-policy-binding $GOOGLE_CLOUD_PROJECT \
      --member="serviceAccount:$PROJECT_NUMBER-compute@developer.gserviceaccount.com" \
      --role="roles/artifactregistry.reader"
    ```
7. Build the image. The dot at the end means "use the Dockerfile in this folder". The name after `-t` is the repository path, the image name, and a tag `v1` for "version 1".
    ```sh
    cd ~/SOFE3290U_L3_P1/BinaryCalculatorWebapp
    docker build -t $REPO_PATH/binarycalculator:v1 .
    ```
    The first build takes a few minutes, because Docker downloads the two base images and Maven downloads its libraries. The output is long and looks different from one Cloud Shell to another, so do not compare it line by line. The build worked if:

    * the first line ends with `FINISHED`, and
    * there is no line that starts with `ERROR`, and
    * near the end there is a line with the name of your image:

    ```text
    naming to us-central1-docker.pkg.dev/<your-project-id>/sofe3290u/binarycalculator:v1
    ```
    If a test fails, the build stops with an `ERROR` line at the `RUN mvn -B clean package` step, and no image is made.
8. Send ("push") the image to Artifact Registry:
    ```sh
    docker push $REPO_PATH/binarycalculator:v1
    ```
9. Check that it arrived:
    ```sh
    gcloud artifacts docker images list $REPO_PATH
    ```
    The list has one line that ends in `/sofe3290u/binarycalculator`.

> **Checkpoint 6:** your image `binarycalculator` is listed in your Artifact Registry repository.

## Step 6: Deploy the web application
1. Create a deployment from your image. The application listens on port 8080.
    ```sh
    kubectl create deployment binarycalculator-deployment --image=$REPO_PATH/binarycalculator:v1 --port=8080
    ```
2. Create a service to give it an external IP:
    ```sh
    kubectl expose deployment binarycalculator-deployment --type=LoadBalancer --name=binarycalculator-service
    ```
3. Wait until the pod is `Running` and the service has an external IP:
    ```sh
    kubectl get deployments
    kubectl get pods
    kubectl get service
    ```
    ```text
    NAME                          READY   UP-TO-DATE   AVAILABLE   AGE
    binarycalculator-deployment   1/1     1            1           30s

    NAME                                           READY   STATUS    RESTARTS   AGE
    binarycalculator-deployment-7f7d9888b6-5lx48   1/1     Running   0          30s

    NAME                       TYPE           CLUSTER-IP      EXTERNAL-IP    PORT(S)          AGE
    binarycalculator-service   LoadBalancer   10.43.196.161   34.123.45.67   8080:30659/TCP   60s
    ```
4. Open a new browser tab and go to this address. It must start with `http://`, not `https://`.
    ```text
    http://<external-ip>:8080
    ```
    The binary calculator from Lab 2 appears, with your group's names and student IDs under it. Add `111` and `1010`; the result is `10001`. The API works too: `http://<external-ip>:8080/add?operand1=111&operand2=1010` shows `10001`.

    Anyone on the internet can now open this address. Your application is deployed.

> **Checkpoint 7:** the calculator opens in a browser at your external IP and gives `111 + 1010 = 10001`.
>
> **Add to your report before you continue (Checkpoint 7):**
> - **Screenshot 4:** the browser at `http://<external-ip>:8080` showing the result page for `111 + 1010 = 10001`, with your group's names and student IDs under it and the address bar visible.

## Step 7: Design task
Now deploy **your own** version of the application, the one you finished in the Lab 2 design task (with `*`, `&` and `|`), and do it with YAML files instead of commands.

1. **Bring your Lab 2 code into Cloud Shell.** Replace the `src` folder in `~/SOFE3290U_L3_P1/BinaryCalculatorWebapp` with the `src` folder of your finished Lab 2 project. Keep the `pom.xml`, `Dockerfile` and `.dockerignore` that are already there. Two ways to do it:
    * Use **Upload** in the three-dot menu above the terminal and choose your `src` folder, then move it into place. Or:
    * `git clone` your own Lab 2 repository in Cloud Shell and copy its `src` folder with `cp -r`.

    Your group's names and student IDs must still be in `BinaryController.java`.
2. **Build and push a second version of the image**, with the tag `v2`:
    ```sh
    cd ~/SOFE3290U_L3_P1/BinaryCalculatorWebapp
    docker build -t $REPO_PATH/binarycalculator:v2 .
    docker push $REPO_PATH/binarycalculator:v2
    ```
    The build runs all your Lab 2 tests. If one fails, the image is not built: fix the code first.
3. **Delete the running deployment and service** from Step 6:
    ```sh
    kubectl delete deployment binarycalculator-deployment
    kubectl delete service binarycalculator-service
    ```
4. **Write two YAML files** of your own, in a new folder `~/SOFE3290U_L3_P1/BinaryCalculator-yaml`:
    * `binarycalculator-deploy.yaml`: a Deployment called `binarycalculator-deployment` that runs **2 replicas** of your `v2` image on container port 8080.
    * `binarycalculator-service.yaml`: a LoadBalancer Service called `binarycalculator-service` on port 8080 that sends traffic to those pods.

    Use the two MySQL files as a model. Think about which lines must change: the names, the labels, the image, the port, the number of replicas, and the `env` section (your application needs none). A YAML file cannot read the `$REPO_PATH` variable, so write the full image path in it; `echo $REPO_PATH` shows it.

    You need these two files in your GitHub repository later. To copy a file from Cloud Shell to your own computer, use the three-dot menu and **Download**, or run `cloudshell download <file-name>` in the folder where the file is.
5. **Deploy with your files:**
    ```sh
    cd ~/SOFE3290U_L3_P1/BinaryCalculator-yaml
    kubectl apply -f binarycalculator-deploy.yaml
    kubectl apply -f binarycalculator-service.yaml
    kubectl get deployments,pods,services
    ```
    You should see the deployment with `2/2` ready, two pods `Running`, and the service with an external IP.
6. **Test in the browser** at `http://<new-external-ip>:8080`. Try one calculation with each of `*`, `&` and `|`. To check by hand: `101 * 11 = 1111`, `1010 & 1100 = 1000`, `1010 | 1100 = 1110`.

> **Checkpoint 8:** your own version of the calculator runs on GKE from your own YAML files, with 2 pods, and `*`, `&` and `|` give correct results.
>
> **Checkpoint 9:** your group gives a live demo to your TA (3 minutes at most, see [Deliverables](#deliverables)). Then **each student** answers one question from your TA about your YAML files, your Dockerfile or one of the commands you ran. This happens in person during your lab session, and group members may not help each other with the question. (Nothing to add to the report for this one.)
>
> **Add to your report before you finish (Checkpoint 8):**
> - **Screenshot 5:** Cloud Shell showing your two `kubectl apply -f` commands and `kubectl get deployments,pods,services` with 2 pods `Running` and the external IP.
> - **Screenshot 6:** the browser at your external IP showing the result pages for `*`, `&` and `|` with correct results, each with your group's names and student IDs and the address bar visible. (Three small screenshots under this one heading are fine.)

## Step 8: Clean up
Do this **after** your TA has seen your live demo and asked the questions, and you have taken all your screenshots. If you finish the lab at home, leave everything running until your lab session. The cluster uses your free credit for as long as it exists, so do not start many days early.

1. Save your work. Download your two YAML files from Cloud Shell (three-dot menu, **Download**, or `cloudshell download <file-name>`) and put them in your GitHub repository (see [Deliverables](#deliverables)).
2. Delete the deployment and the service:
    ```sh
    cd ~/SOFE3290U_L3_P1/BinaryCalculator-yaml
    kubectl delete -f binarycalculator-deploy.yaml
    kubectl delete -f binarycalculator-service.yaml
    ```
3. Decide about the cluster:
    * **If you will do Part 2 in the next few days,** you may keep the cluster and the Artifact Registry repository. Part 2 uses both. They keep using your free credit while they exist.
    * **Otherwise, delete the cluster.** You can create it again in ten minutes with the command from Step 2.
        ```sh
        gcloud container clusters delete sofe3290u --zone=us-central1-a
        ```
4. Check that nothing was left behind:
    ```sh
    kubectl get deployments,services
    gcloud container clusters list
    ```

## Deliverables
Your group hands in these things **by the end of your lab session**:

1. **GitHub repository** with the `BinaryCalculatorWebapp` folder as you deployed it in Step 7 (your Lab 2 code, the `pom.xml` and the `Dockerfile`), your two YAML files, and the `AI-USE.md` file (see [AI-use record](#ai-use-record)). Leave out the `target` folder: it only holds the files Maven builds, and Maven makes it again every time you build.
2. **Report**, one per group. One group member submits it on Canvas as an attached file. The Google Docs link is in its header.

### How it is marked (10 points)

| Part | Points | Who gets it |
| --- | --- | --- |
| 6 screenshots in the report, 0.3 each | 1.8 | The group |
| 2 written answers in the report, 0.6 each | 1.2 | The group |
| AI-use record | 3 | The group |
| Live demo | 1 | The group |
| Your own answer to one question from your TA | 3 | Each student |
| **Total** | **10** | |

**A student who is not there in person does not get a mark for this lab**, even if the group finished it. If you cannot attend, see [Group work](#group-work) for what to do.

### GitHub repository
Your repository is one of these:

* **public**, or
* **private**, with all three TAs added as collaborators:

| TA | GitHub username |
| --- | --- |
| TA 1 | `johnrychristian11` |
| TA 2 | `<TA 2 username>` |
| TA 3 | `<TA 3 username>` |

A repository that your TAs cannot open cannot be marked.

### Hard requirements
These two things must be handed in. **If either one is missing, your group gets 0 points for this lab.**

* **The AI-use record** (`AI-USE.md`), with everything it asks for. See [AI-use record](#ai-use-record).
* **The two written answers** in your report.

A written answer that is there but weak only loses its own points.

### Everyone must contribute
* **GitHub:** every group member must have commits in the repository. Commits made after the lab session are not counted.
* **Google Doc:** every group member must have edits in the version history. Your TA checks it through the Google Docs link, so the document must be shared with your TA as **Editor**.
* **A student with no commits or no edit history gets 0 points for this lab.**

### Live demo (3 minutes at most)
* Show every checkpoint **running**. Each student shows the part they worked on.
* Say what you learned and what problems you had.
* Do not show the report. It is checked separately, to save time.

Your TA may give you two binary numbers to try on your deployed calculator, or ask you to delete one of your two pods and show what happens.

### Question from your TA
After the demo, your TA asks **each student one question** about the work. You answer alone, without notes and without help from your group. These 3 points are your own.

### Report checklist
Your report must contain all of these.

| Item | From | What it shows |
| --- | --- | --- |
| Header | Start of the lab | Google Docs link, GitHub link, student names, student IDs, date |
| Screenshot 1 | Checkpoint 2 | `kubectl get nodes`, all nodes `Ready` |
| Written answer 1 | Step 3 | Why the pod failed and why the fix works |
| Screenshot 2 | Checkpoint 3 | `mysql-service` with an external IP, and the login as `user` |
| Screenshot 3 | Checkpoint 5 | The pod replaced by a new one, and the missing table |
| Written answer 2 | Checkpoint 5 | What Kubernetes did, and why the data is gone |
| Screenshot 4 | Checkpoint 7 | The calculator at your external IP with your group's names and student IDs |
| Screenshot 5 | Checkpoint 8 | Your YAML files applied, 2 pods `Running`, the external IP |
| Screenshot 6 | Checkpoint 8 | Results of `*`, `&` and `\|` at your external IP |
| Who did what | End of the report | A short summary of what each group member did and wrote |

### AI-use record
You may use AI tools in this lab. Your group must show how it used them, for both the code and the report.

Create a file called `AI-USE.md` at the top level of your repository. If nobody in your group used AI tools, write "No AI was used." and nothing else is needed.

If you used AI, the file must have:

1. **AI statement:** which tools you used, who used them, what for (code, report or both), and what you checked or changed yourselves.
2. **Conversation links:** a public share link for every AI conversation you used. Open each link in a private browser window to check that it works.
3. **Skill screenshots:** if you used skills, a screenshot of each one. Put the pictures in the repository and link them in the file.

Rules:

* Your AI statement must match what you share. If the statement says one thing and the conversations show another, you lose points.
* If a tool cannot make a public link (for example code completion in your editor), add screenshots of how you used it instead.
* Before you make a conversation public, check that it has no personal information in it.
* The AI-use record is a hard requirement. **If a required part is not uploaded, your group gets 0 points for this lab.**

Being honest here does not cost marks. Your TA may ask any of you to explain any part of what you submit.

## Troubleshooting

> **Note:** this list only covers errors that came up while this lab was being prepared. Every machine can have its own problems. Always work with your group to solve the issue.

| What you see | Likely cause and fix |
| --- | --- |
| `The connection to the server localhost:8080 was refused` when running `kubectl` | Cloud Shell restarted and `kubectl` no longer knows your cluster. Run `gcloud container clusters get-credentials sofe3290u --zone=us-central1-a`. |
| `gcloud` asks you to pick a project, or says the project is `(unset)` | Run `gcloud config set project <your-project-id>`. |
| `Failed to find attribute [project]` or `The [repository] resource is not properly specified` | Cloud Shell restarted and forgot your project, so the project ID is missing from the prompt. Run `gcloud config set project <your-project-id>`, then run the command again. If you had already set `REPO_PATH`, set it again too. |
| The cluster cannot be created: not enough resources, or quota exceeded | Use another zone (for example `us-east1-b`) in both commands of Step 2, or use `--num-nodes=2`. |
| Pod status `CrashLoopBackOff` or `Error` | The program in the container stops with an error. Read it with `kubectl logs <pod-name>`. |
| Pod status `ImagePullBackOff` or `ErrImagePull` | Kubernetes cannot download the image. Run `kubectl describe pod <pod-name>` and read the Events at the bottom. Usual causes: a typing mistake in the image path or tag, the image was not pushed (Step 5.8), or the permission from Step 5.6 is missing. |
| Pod status `Pending` for several minutes | The cluster has no room. Check `kubectl get nodes`; delete deployments you no longer need. |
| EXTERNAL-IP stays `<pending>` | Wait a minute or two and run `kubectl get service` again. |
| The browser cannot open the page | Use `http://`, not `https://`, and add `:8080` after the IP. Check that the pod is `Running`. |
| `docker push` says `denied` or `Unauthenticated` | Run Step 5.5 again. |
| `docker build` or `docker push` complains about an invalid name, or the name starts with `/binarycalculator` | `$REPO_PATH` is empty because Cloud Shell restarted. Run the `REPO_PATH=...` line from Step 5.4 again. |
| `docker build` stops with `BUILD FAILURE` | A test failed or the code does not compile. Scroll up to the first `[ERROR]` line. Fix the code as you did in Lab 2. |
| `error: error parsing ...yaml` or `error converting YAML to JSON` | The indentation in your YAML file is wrong, or it contains a tab. The message gives a line number. Compare with the MySQL files. |
| `ERROR 2003 (HY000): Can't connect to MySQL server` | The pod is not `Running` yet, or the IP is wrong. Check `kubectl get pods` and `kubectl get service`. |
| `ERROR 1045 (28000): Access denied for user` | Wrong user or password, or a space after `-u`, `-p` or `-h`. For the generated root password in Step 3, copy only the text after `GENERATED ROOT PASSWORD: ` from the log of the **new** pod, and paste it once. After this error you are back in Cloud Shell, so run the login command again. |
| `-bash: ALTER: command not found` (or `show`, `create`, `select`) | You typed an SQL command in Cloud Shell. SQL commands only work at the `mysql>` prompt. Log in to MySQL first, and check that the login did not end with `Access denied`. |
