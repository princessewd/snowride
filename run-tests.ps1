# Compile le projet et lance le test de Dijkstra dans le terminal.
# Usage (depuis la racine du projet) :
#   .\run-tests.ps1                      -> domaine src/DomaineFictif.txt
#   .\run-tests.ps1 src/Bonneval.txt     -> autre domaine
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
Set-Location $PSScriptRoot

javac -encoding UTF-8 -d out (Get-ChildItem src/model/*.java).FullName test/TestDijkstra.java
if ($LASTEXITCODE -ne 0) { Write-Host "Echec de la compilation"; exit 1 }

java "-Dstdout.encoding=UTF-8" -cp out TestDijkstra @args
exit $LASTEXITCODE
