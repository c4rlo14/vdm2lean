#!/bin/bash
set -e
VDMJ=$(find ~/.m2 -name "vdmj-4.8.0-SNAPSHOT.jar" | head -1)
mvn -q clean compile
java -cp "$VDMJ:target/classes" com.fujitsu.vdmj.plugins.VDMJ \
	-vdmsl -i "${1:-corpus/Slice0.vdmsl}"
