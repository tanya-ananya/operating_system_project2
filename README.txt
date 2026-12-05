## Project 2 - Concurrent Job Processing

Language: Java
Operating System: Mac
IDE Used: VS Code
Javac 25.0.1
Seed: 7

Build: javac -d out src/*.java
Run: java -cp out ProcessMain cv config/public.cfg or java -cp out ProcessMain sem config/public.cfg

## Configuration: 
File: config/public.cfg
There is one key = value per line. The keys accepted are: mode, seed, jobs, producers, consumers, capacity, and delay ms. Lines that start with '#' and blank spaces are ignored.

# File System
OS_project2/
 |_ src/                     final race experiment and both queue modes, plus any build files
    |_ Config.java           reads and checks configurations
    |_ Jobs.java             values and formulas for jobs
    |_ ProcessMain.java      entry point for program
 |_ checker/                 final independently runnable checker source and any build files
 |_ config/                  saved valid and invalid test configurations
    |_ public.cfg            main public test configuration
    |_ public_test1.cfg      public test configuration for first investigation regarding wrong inputs
 |_ evidence/                design and test investigations
    |_ test1/                first investigation
       |_ Config.java        old config file with errors (before fixes to checks) 
       |_ explanation.txt    text file containing investigation details and explanations
    |_ design.txt            text file containing design documentation and details
    |_ smoke/                first investigation
       |_ SmokeTest.java     written test for two workers and print order 
       |_ explanation.txt    text file containing commands and outputs from smoke test
 |_ traces/                  raw traces organized by mode and test, five stress runs per mode summaries, checker verdicts and exit statuses, invalid-input output, and clearly labeled corrupted copies
 |_ AI_USE.txt               disclosed AI usage throughout project. AI use is also disclosed in investigations regarding debugging.
 |_ README.txt               environment, exact build/run/checker/test instructions, file organization, and limitations

