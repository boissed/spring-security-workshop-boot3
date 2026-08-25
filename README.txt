This version is a upgrade from the module spring-security-workshop-code
It upgrade from (Java 11, Spring Boot 2) to (Java 17, Spring Boot 3)

0) get the code from github
=> tutorial link
==> https://www.youtube.com/watch?v=iJ2muJniikY&ab_channel=Devoxx

1) run with Gradle window
devoxx => Tasks => application => bootRun

2) http://localhost:8080/
=> go to public page (don't need authentification)

3) http://localhost:8080/private
=> go to private page (need authentification)

4) localhost:8080/login
=> go to login page

5) http://localhost:8080/logout
=> go to logout page

6) authenticate with regular user
=> localhost:8080/private
=> enter user as username
=> enter password as password
=> go to private page
user:password  (in memory)

7) authenticate with google openID
=> setting is done on google cloud console (relate to my account boissed@gmail.com)
=> console.cloud.google.com => OAuth 2.0 client ID => devoxx-be
==> set values of client-id and client-secret in application.yml
=> go to http://localhost:8080/private
=> click google button
=> google popup window that ask credential for first time
==> enter credential relate to boissed@gmail.com
==> will not ask on other time (we can configure our application to ask each time - not efficient)
==> login page will display "Cannot log in right now: rate limited" if we try more that one time in 60 seconde
to login by clicking the google button

8) authenticate with Robot
curl --header "x-robot-password: beep-boop" http://localhost:8080/private
=> via console dans intellij (Git Bash console on the menu)
==> expected result:
===> Welcome to this very private page, ~[Mr Robot]~! 🥳🎉🍾

9) authenticate with special user daniel that have admin role
=> localhost:8080/private
=> enter daniel as username
=> any password will work
=> go to private page

10) Basic Authentication
curl -u user:password http://localhost:8080/private
=> via console dans intellij
==> expected result:
===> Welcome to this very private page, ~[user]~! 🥳🎉🍾

Remarque:
a) Ce module n'utilise pas les sessions de spring ce qui veux dire
que les session sont en mémoire et manager par le container tomcat

Nous avons donc un cookie JSESSIONID

Voir le module spring-session-sample-boot-redis ou les session sont manager
par spring et Redis

Dans ce cas nous avons un cookie SESSION au lieu de JSESSIONID et les session
sont sauvegarder dans la BD redis



