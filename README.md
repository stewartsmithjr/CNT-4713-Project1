Project 1 – Web Status Monitor

Member:
Stewart Smith Jr – 6587735

Language Used:
Java

SSL Library Used:
None

Compiling Instructions:

Compile:
javac monitor.java

Run:
java monitor <urls-file>

Example:
java monitor urls-file.txt

Project Description:
This project implements a web status monitor that reads URLs from a text file, establishes TCP connections to web servers, sends HTTP requests, analyzes HTTP response messages, and reports URL statuses. The program detects network errors, handles 2XX success responses, 3XX redirections, and 4XX client errors. It follows URL redirections and retrieves referenced image objects found in HTML pages. HTTPS monitoring was not implemented.

Files Submitted:

* monitor.java
* readme.txt
