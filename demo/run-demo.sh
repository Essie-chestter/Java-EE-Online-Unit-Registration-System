#!/usr/bin/env bash
# Runs the real application on Payara Micro with an H2 database, for demos and screenshots
# (for example in GitHub Codespaces). Production uses Payara Server + MySQL: see README.
set -euo pipefail
cd "$(dirname "$0")/.."

PAYARA_VERSION=6.2024.6
H2_VERSION=2.2.224
LIB=.demo-lib
mkdir -p "$LIB"

echo "==> Building and testing (mvn clean package)"
mvn -B -q clean package

echo "==> Making a demo copy of the WAR without the HTTPS-only rule"
rm -rf target/demo && mkdir -p target/demo
(cd target/demo && jar xf ../unitreg.war \
  && sed -i '/<security-constraint>/,/<\/security-constraint>/d' WEB-INF/web.xml \
  && sed -i 's#<secure>true</secure>#<secure>false</secure>#' WEB-INF/web.xml \
  && jar cf ../unitreg-demo.war .)

MAVEN=https://repo1.maven.org/maven2
[ -f "$LIB/payara-micro.jar" ] || { echo "==> Downloading Payara Micro $PAYARA_VERSION";
  curl -fsSL -o "$LIB/payara-micro.jar" "$MAVEN/fish/payara/extras/payara-micro/$PAYARA_VERSION/payara-micro-$PAYARA_VERSION.jar"; }
[ -f "$LIB/h2.jar" ] || { echo "==> Downloading H2 $H2_VERSION";
  curl -fsSL -o "$LIB/h2.jar" "$MAVEN/com/h2database/h2/$H2_VERSION/h2-$H2_VERSION.jar"; }

echo "==> Starting Payara Micro on port 8080"
echo "    When you see 'Payara Micro ... ready', open the forwarded port 8080 and go to /unitreg/"
echo "    Demo login: BIT/001/2024  /  Student@2026"
exec java -jar "$LIB/payara-micro.jar" \
  --addLibs "$LIB/h2.jar" \
  --postbootcommandfile demo/postboot.asadmin \
  --deploy target/unitreg-demo.war \
  --contextroot unitreg \
  --port 8080
