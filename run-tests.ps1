# Compile le projet et lance les tests dans le terminal.
# Usage (depuis la racine du projet) : .\run-tests.ps1
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
Set-Location $PSScriptRoot

javac -encoding UTF-8 -d out (Get-ChildItem src/model/*.java).FullName (Get-ChildItem src/controller/*.java).FullName (Get-ChildItem test/*.java).FullName
if ($LASTEXITCODE -ne 0) { Write-Host "Echec de la compilation"; exit 1 }

Write-Host "##################### TESTS DIJKSTRA #####################"
java "-Dstdout.encoding=UTF-8" -cp out TestDijkstra

Write-Host ""
Write-Host "####################### TESTS BFS ########################"
java "-Dstdout.encoding=UTF-8" -cp out TestBFS

Write-Host ""
Write-Host "####################### TESTS DFS ########################"
java "-Dstdout.encoding=UTF-8" -cp out TestDFS

Write-Host ""
Write-Host "################## TESTS FORD-FULKERSON ##################"
java "-Dstdout.encoding=UTF-8" -cp out TestFord

Write-Host ""
Write-Host "################## TESTS CAS LIMITES #####################"
java "-Dstdout.encoding=UTF-8" -cp out TestCasLimites

Write-Host ""
Write-Host "################ TESTS CHARGEMENT DOMAINE ################"
java "-Dstdout.encoding=UTF-8" -cp out TestPisteRemontee
