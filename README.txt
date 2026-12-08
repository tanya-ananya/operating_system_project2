Project 2 - Concurrent Job Processing

Language: Java
Operating System: MacOS
IDE Used: VS Code
JDK: 25.0.1
Seed: 7

Build: javac -d out src/*.java
Run: java -cp out ProcessMain cv config/public.cfg or java -cp out ProcessMain sem config/public.cfg

Configuration: 
File: config/public.cfg
There is one key = value per line. The keys accepted are: seed, jobs, producers, consumers, capacity, and delay_ms. Lines that start with '#' and blank spaces are ignored. Ranges for for the keys: seed 0-9999, jobs 0-10000, producers 1-8, consumers 1-8, capacity 1-64, delay_ms 0-10. Blank and comment lines are ignored while others that do not fit the requirements will result in an error.

Build: 
javac -d out src/*.java
javac -d out evidence/smoke/SmokeTest.java

Clean Build:
rm -rf out out-checker
javac -d out src/*.java
javac -d out-checker checker/*.java
javac -d out evidence/smoke/SmokeTest.java

Section 3: 
java -cp out SmokeTest

CtrlRace:
java -cp out CtrlRace_v2 forced
java -cp out CtrlRace_v2 repaired

Queue:
java -cp out ProcessMain cv config/public.cfg
java -cp out ProcessMain sem config/public.cfg

Run Queue: 
java -cp out ProcessMain <cv|sem> <config-file> [output-folder]
cv = mutex + condition variables, sem = semaphores + mutex
The mode will be in the command line to be selected with no menu, the events.csv and summary.txt are recorded in the output folder. An exit status of 0 is a success, 2 is bad usage, or an invalid confuguration, and 1 is a failed attempt

Traces:
javac -d out src/*.java
java -cp out ProcessMain cv config/public.cfg traces/cv/public
java -cp out ProcessMain sem config/public.cfg traces/sem/public

Trace Checker:
javac -d out-checker checker/*.java
java -cp out-checker TraceCheck config/public.cfg traces/cv/public/events.csv

Checker:
java -cp out-checker TraceCheck <config-file> <events.csv>

Race
java -cp out CtrlRace_v2 forced
java -cp out CtrlRace_v2 repaired
Evidence: evidence/race_report.txt

Tests
java -cp out Testing
This will run all valid cases in cv and semaphore modes, run checker on every trace, and the four invalid instances. Results are stored in traces.

Invalid Input:
traces/invalid-input/<case>/<mode>/  (config + rejection.txt ending with exit=2)

Investigations:
Saved two investigations (from sections one and three), with a copy of the relevant program and report.

Git Log:
local git history is saved in evidence

File System
OS_project2/
 |_ src/                     final race experiment and both queue modes, plus any build files
    |_ Config.java           reads and checks configurations
    |_ Jobs.java             values and formulas for jobs
    |_ ProcessMain.java      entry point for program
    |_ CtrlRace.java         sets two workers and a counter
    |_ CtrlRace_v2.java      second version that tests with a forced and repaired program
    |_ Queue.java            shared mutex, deque, statistics
    |_ CvQueue.java          mutex and condition variables
    |_ SemaphoreQueue.java   mutex and semaphore
    |_ Testing.java          file to coordinate testing
 |_ checker/                 final independently runnable checker source and any build files
     |_ TraceCheck.java.     mutex and semaphore
 |_ config/                  saved valid and invalid test configurations
    |_ public.cfg            main public test configuration
    |_ public_test1.cfg      public test configuration for first investigation regarding wrong inputs
    |_ few_jobs.cfg          configuration with fewer jobs
    |_ no_work.cfg           configuration with no jobs
    |_ personal_workload.cfg configuration with personalized values
    |_ stress.cfg            configuration with higher values
    |_ tiny_buffer.cfg       configuration with fewer values
    |_ invalid_capacity.cfg  configuration with 0 capacity
    |_ invalid_duplicate.cfg configuration with duplicated seed value
    |_ invalid_missing.cfg   configuration with a missing value
    |_ invalid_integer.cfg   configuration with different integer
 |_ evidence/                design and test investigations
    |_ investigation1/       first investigation
       |_ Config.java        old config file with errors (before fixes to checks) 
       |_ report.txt         text file containing investigation details and explanations
    |_ investigation2/       second investigation
       |_ CtrlRace_v2.java   old CtrlRace's second version file with errors (before fixes to checks) 
       |_ report.txt         text file containing investigation details and explanations   
    |_ design.txt            text file containing design documentation and details
    |_ early_runs/           earlier runs using program
       |_ cv/                condition variables for few_jobs, no_work, personal_workload, public, stress, and tiny buffer 
       |_ invalid_input/     condition variables for invalid_capacity, invalid_duplicate, invalid_integer, invalid_missing 
       |_ sem/               semaphore for few_jobs, no_work, personal_workload, public, stress, and tiny buffer 
       |_ INDEX.txt          indexed outputs
    |_ section5/             earlier runs from secton 5
       |_ cv/                events.csv and summary.txt for condition variables
       |_ sem/               events.csv and summary.txt for semaphore
    |_ smoke/                smoke test
       |_ SmokeTest.java     SmokeTest file for configuration
       |_ details.txt        details regarding the smoke test's implementation and results
    |_ race_report.txt       report of the race 
 |_ traces/                  raw traces organized by mode and test, five stress runs per mode summaries, checker verdicts and exit statuses, invalid-input output, and clearly labeled corrupted copies
     |_ corrupted/           corrupted traces for duplicate_enq and wrong_result
     |_ cv/                  condition variables for few_jobs, no_work, personal_workload, public, stress, and tiny buffer 
     |_ sem/                 semaphore for few_jobs, no_work, personal_workload, public, stress, and tiny buffer
     |_ invalid_input/       condition variables for invalid_capacity, invalid_duplicate, invalid_integer, invalid_missing
     |_ INDEX.txt            indexed outputs
 |_ AI_USE.txt               disclosed AI usage throughout project. AI use is also disclosed in investigations regarding debugging.
 |_ README.txt               environment, exact build/run/checker/test instructions, file organization, and limitations

 Limitations:
 - tested on MacOS only
 - No thresholds for speed
 - events is only saved after a complete run
 - no timeout commands used 

Resources Used:
CyclicBarrier for Section 3, part 2: https://www.geeksforgeeks.org/java/cyclicbarrier-in-java-with-examples/
Locks in Multi-Threaded: https://www.geeksforgeeks.org/java/how-to-use-locks-in-multi-threaded-java-program/
Atomic Integer: https://medium.com/@reetesh043/understanding-atomic-integer-in-java-c0f2aafe6837
Reentrant Lock: https://www.geeksforgeeks.org/java/reentrant-lock-in-java/
setUncaughtExceptionHandler: https://medium.com/@rakeshkumarmoon/java-uncaughtexceptionhandler-hidden-gem-of-exception-handling-83feae7fca00