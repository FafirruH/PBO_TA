$env:BENGKEL_DB_PASSWORD = 'passowrd kalian'
$jar = "$env:USERPROFILE\.m2\repository\org\postgresql\postgresql\42.7.13\postgresql-42.7.13.jar"
javac -cp ".;$jar" *.java

jalan
java -cp ".;$jar" BengkelApp