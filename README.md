# template
Run using IntelliJ run button in `Main` class or using:
```bash
mvn exec:java -Dexec.mainClass="dk.itu.Main"
```

How binary loading works now:
```bash
mvn exec:java -Dexec.mainClass="dk.itu.Main"
```
The app always uses the `bornholm` map.
If `bornholm.bin` exists in the project folder, it loads that file directly.
If `bornholm.bin` does not exist, it loads `bornholm` from the resource files and automatically creates `bornholm.bin` for the next run.
The same works with any other files, such as `tuna` or `samso`
