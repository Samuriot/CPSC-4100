import subprocess

command = "java fuck.java ../ass3Tests/test20"
result = subprocess.run(command, shell=True, capture_output=True, text=True)

if result.returncode == 0:
    print("Command executed successfully:")
    print(result.stdout)
else:
    print(f"Command failed with error code {result.returncode}:")
    print(result.stderr)