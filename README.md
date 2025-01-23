# Building

Each Java project has a `build` script for both Bash and PowerShell. This calls `mvn package` to generate a `.JAR` file and afterwards `docker build` to generate the Docker image.

Messaging-utilities-3.4 is an exception, it only runs `mvn install` since it is only used as a library for the other projects.

The `build` script in the repository's root calls all of the `build` scripts one after another.

# Running / deploying

At the repository's root there is a `deploy` script for both Bash and PowerShell. It calls `docker compose up` for DTU Pay's compose file. This starts all of the containers making up our DTU Pay service.

# Testing 

## Service tests

Every microservice project has a `test` script for both Bash and PowerShell. This calls `mvn test`, this executes their service tests. One note is that when calling `mvn package` that also starts the testing phase, meaning the service are also executed when building. However calling the `test` script skips the additional phases that the `mvn package` command has, as well as the `Docker build` command.

## End-to-end tests

In the repository's root there is a `e2e-tests` script that calls `mvn test` in the client project. 

# Development tools

| Tool | Version | Installation method |
|-|-| -|
| Visual Studio Code | 1.96.4 | [Official download](https://code.visualstudio.com/download) |
| Java Development Kit | OpenJDK 21.0.5 | `apt install openjdk-21-jdk-headless` |
| Apache Maven | 3.8.8 | `apt install maven` |
| Docker | 27.4.1 | [Official installation guide](https://docs.docker.com/engine/install/ubuntu) |

## Setup VS Code

1. Open the [workspace file](./.vscode/dtu-pay.code-workspace)

2. Import and use the [profile file](./.vscode/Java.code-profile)

# Links

- [GitLab](https://gitlab.gbar.dtu.dk/02267-group-7/dtu-pay)

- [Jenkins](http://fm-07.compute.dtu.dk:8282/)
  - Username: `huba`
  - Password: TBD