PUT THE JDBC DRIVER HERE (one .jar file)

The program talks to the XAMPP database through a driver file that you download once.
Download ONE of these and copy it into this "lib" folder (next to ikimina.jar):

  MariaDB driver (best match for XAMPP):
  https://repo1.maven.org/maven2/org/mariadb/jdbc/mariadb-java-client/3.4.1/mariadb-java-client-3.4.1.jar

  or the MySQL driver:
  https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar

Any version number is fine. Then start MySQL in the XAMPP Control Panel and start the program.
If no driver or no database is found, the program still starts and uses the local file instead.
