Project 2 - Concurrent Job Processing

Language: Java
Operating System: Mac
IDE Used: VS Code
Javac 25.0.1
Seed: 7

Build: javac -d out src/*.java
Run: java -cp out ProcessMain cv config/public.cfg or java -cp out ProcessMain sem config/public.cfg

Configuration: 
File: config/public.cfg
There is one key = value per line. The keys accepted are: mode, seed, jobs, producers, consumers, capacity, and delay ms. Lines that start with '#' and blank spaces are ignored.

Build: 
javac -d out src/*.java
javac -d out evidence/smoke/SmokeTest.java

Section 3: java -cp out SmokeTest

CtrlRace:
java -cp out CtrlRace_v2 forced
java -cp out CtrlRace_v2 repaired

Queue:
java -cp out ProcessMain cv config/public.cfg
java -cp out ProcessMain sem config/public.cfg

Traces:
javac -d out src/*.java
java -cp out ProcessMain cv config/public.cfg traces/cv/public
java -cp out ProcessMain sem config/public.cfg traces/sem/public

File System
OS_project2/
 |_ src/                     final race experiment and both queue modes, plus any build files
    |_ Config.java           reads and checks configurations
    |_ Jobs.java             values and formulas for jobs
    |_ ProcessMain.java      entry point for program
    |_ CtrlRace.java         sets two workers and a counter
    |_ CtrlRace_v2.java      second version that tests with a forced and repaired program
 |_ checker/                 final independently runnable checker source and any build files
 |_ config/                  saved valid and invalid test configurations
    |_ public.cfg            main public test configuration
    |_ public_test1.cfg      public test configuration for first investigation regarding wrong inputs
 |_ evidence/                design and test investigations
    |_ investigation1/       first investigation
       |_ Config.java        old config file with errors (before fixes to checks) 
       |_ report.txt         text file containing investigation details and explanations
    |_ investigation2/       second investigation
       |_ CtrlRace_v2.java   old CtrlRace's second version file with errors (before fixes to checks) 
       |_ report.txt         text file containing investigation details and explanations   
    |_ design.txt            text file containing design documentation and details
    |_ smoke/                first investigation
       |_ SmokeTest.java     written test for two workers and print order 
       |_ explanation.txt    text file containing commands and outputs from smoke test
 |_ traces/                  raw traces organized by mode and test, five stress runs per mode summaries, checker verdicts and exit statuses, invalid-input output, and clearly labeled corrupted copies
 |_ AI_USE.txt               disclosed AI usage throughout project. AI use is also disclosed in investigations regarding debugging.
 |_ README.txt               environment, exact build/run/checker/test instructions, file organization, and limitations

Resources Used:
CyclicBarrier for Section 3, part 2: https://www.geeksforgeeks.org/java/cyclicbarrier-in-java-with-examples/
Locks in Multi-Threaded: https://www.geeksforgeeks.org/java/how-to-use-locks-in-multi-threaded-java-program/
Atomic Integer: https://medium.com/@reetesh043/understanding-atomic-integer-in-java-c0f2aafe6837
Reentrant Lock: https://www.geeksforgeeks.org/java/reentrant-lock-in-java/
setUncaughtExceptionHandler: https://medium.com/@rakeshkumarmoon/java-uncaughtexceptionhandler-hidden-gem-of-exception-handling-83feae7fca00