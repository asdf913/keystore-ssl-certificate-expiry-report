# keystore-ssl-certificate-expiry-report

## Build
<pre>mvn clean package</pre>

## Run

### Specify the <b>key store</b> file only

<pre>java -jar keystore-ssl-certificate-expiry-report-0.0.1-SNAPSHOT.jar file=cacerts</pre>
<pre>file=cacerts
date=2026-12-08 23:24:43
debian:baltimore_cybertrust_root.pem            2025-05-13 07:59:00
debian:security_communication_root_ca.pem       2023-09-30 12:20:49
debian:entrust_root_certification_authority.pem 2026-11-28 04:53:42</pre>


### Specify the <b>key store</b> file and <b>date</b>

<pre>java -jar keystore-ssl-certificate-expiry-report-0.0.1-SNAPSHOT.jar file=cacerts date=2026-11-27</pre>
<pre>file=cacerts
date=2026-11-27 00:00:00
debian:baltimore_cybertrust_root.pem            2025-05-13 07:59:00
debian:security_communication_root_ca.pem       2023-09-30 12:20:49</pre>


## Reference
<a href="https://docs.oracle.com/en/java/javase/27/docs/specs/security/standard-names.html#keystore-types">Java Security Standard Algorithm Names</a>
<img width="1431" height="220" alt="image" src="https://github.com/user-attachments/assets/915ef850-0ee8-49bf-b066-799ab259d1ac" />
