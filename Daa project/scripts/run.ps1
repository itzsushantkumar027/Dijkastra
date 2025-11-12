$ErrorActionPreference = "Stop"

if (!(Test-Path -Path out)) {
	Write-Error "Build output not found. Run ./scripts/compile.ps1 first."
}

java -cp out graph.Main


