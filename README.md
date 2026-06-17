# LTNC
cai java:
sudo apt install openjdk-17-jdk -y
java -version


tao file output
mkdir -p out
find src -name "*.java" | xargs javac -d out -encoding UTF-8

chay :
mvn spring-boot:run
