# Hadoop MapReduce: K-Means Clustering

[cite_start]This project implements the **K-Means clustering algorithm** using **Hadoop MapReduce**[cite: 4]. [cite_start]It demonstrates how to use distributed computing to cluster data points from the **Iris dataset** into groups representing flower species[cite: 9, 11].

Additionally, a standard `WordCount` example is included as a starter exercise.

## 📂 Project Overview

The experiment focuses on iteratively refining centroids until convergence.
* [cite_start]**Dataset:** Iris dataset (Sepal/Petal length and width)[cite: 9, 10].
* [cite_start]**Goal:** Cluster samples into three distinct groups[cite: 11].
* **Technology:** Java, Hadoop MapReduce (HDFS).

## ⚙️ How It Works

### [cite_start]The MapReduce Process [cite: 41]
1.  [cite_start]**Mapper:** * Reads data points from HDFS[cite: 43].
    * [cite_start]Calculates the Euclidean distance between the point and existing centroids[cite: 44].
    * [cite_start]Assigns the point to the nearest centroid ID[cite: 45].
2.  **Reducer:**
    * [cite_start]Receives all points assigned to a specific centroid[cite: 47].
    * [cite_start]Computes the new average (mean) of these points[cite: 48].
    * [cite_start]Outputs the updated centroid coordinates for the next iteration[cite: 49].

### Convergence
[cite_start]In this experiment, the algorithm typically converges after approximately **3 iterations**, where centroids stabilize[cite: 39, 40].

## 🛠️ Files Included

* **`KMeans.java`**: The main MapReduce driver, Mapper, and Reducer classes.
* **`WordCount.java`**: A basic MapReduce example for counting word frequencies.
* [cite_start]**`data.txt` / `iris.data`**: The input dataset containing flower measurements[cite: 53].
* [cite_start]**`centroids.txt`**: Initial random centroid points to start the clustering[cite: 53].
* [cite_start]**`Final_Report.pdf`**: Detailed project documentation and execution results[cite: 54].

## 🚀 Setup & Execution

### 1. Data Preparation
Ensure your Hadoop environment is configured. You need to place the input data and initial centroids into HDFS.


# Create input directory in HDFS
hdfs dfs -mkdir -p /user/mohamedsaker/kmeans/input/

# Upload files to HDFS
hdfs dfs -put data.txt centroids.txt /user/mohamedsaker/kmeans/input/




2. Running the Job
Compile the Java file and create a JAR (e.g., kmeans.jar), then execute the following command:


hadoop jar kmeans.jar KMeans /user/mohamedsaker/kmeans/input/data.txt /user/mohamedsaker/kmeans/input/centroids.txt /user/mohamedsaker/kmeans/output



3. Viewing Results
The final centroids will be stored in the output directory specified.

📊 Sample Results
After convergence, the final centroids for the clusters were approximately:

Cluster 0: 5.006, 3.418, 1.464, 0.244

Cluster 1: 5.580, 2.633, 3.987, 1.233

Cluster 2: 6.554, 2.974, 5.300, 1.866





🐛 Troubleshooting
During development, the following issues were resolved:


HDFS Path Errors: Ensured input/output directories were correctly created/cleared using hdfs dfs -ls.


Job Configuration: Fixed main class definitions in the JAR file.
