# Scripts

| Name | Purpose |
| - | - |
| [build](./build.sh) | Calls all of the projects' `build` scripts. This also executes the projects' service tests. |
| [deploy](./deploy.sh) | Executes `docker compose up` to start the containers |
| [e2e-tests](./e2e-tests.sh) | Executes `mvn test` in the `Client` project |
| [teardown](./teardown.sh) | Executes `docker compose down` to stop the containers |
| [build_deploy](./build_deploy.sh) | Calls [build](./build.sh) and then [deploy](./deploy.sh) |
| [build_deploy_e2e-test](./build_deploy_e2e-test.sh) | Calls [build](./build.sh), then [deploy](./deploy.sh) and then [e2e-tests](./e2e-tests.sh) |
| [build_deploy_e2e-test_teardown](./build_deploy_e2e-test_teardown.sh) | Calls [build](./build.sh), then [deploy](./deploy.sh), then [e2e-tests](./e2e-tests.sh) and then [teardown](./teardown.sh)|
| [FacadeService/build](./FacadeService/build.sh) | Executes `mvn package` and then `docker compose build` for the Facade project |
| [Messaging-utilities/build](./messaging-utilities-3.4/build.sh) | Executes `mvn install` Messaging-utilities project |
| [UserService/build](./UserService/build.sh) | Executes `mvn package` and then `docker compose build` for the User project |
| [UserService/test](./UserService/test.sh) | Executes `mvn test` for the User project |
| [TokenService/build](./TokenService/build.sh) | Executes `mvn package` and then `docker compose build` for the Token project |
| [TokenService/test](./TokenService/test.sh) | Executes `mvn test` for the Token project |
| [PaymentService/build](./PaymentService/build.sh) | Executes `mvn package` and then `docker compose build` for the Payment project |
| [PaymentService/test](./PaymentService/test.sh) | Executes `mvn test` for the Payment project |
| [ReportService/build](./ReportService/build.sh) | Executes `mvn package` and then `docker compose build` for the Report project |
| [ReportService/test](./ReportService/test.sh) | Executes `mvn test` for the Report project |

## Building

Each Java project has a `build` script for both Bash and PowerShell. This calls `mvn package` to generate a `.JAR` file and afterwards `docker build` to generate the Docker image.

Messaging-utilities-3.4 is an exception, it only runs `mvn install` since it is only used as a library for the other projects.

The `build` script in the repository's root calls all of the `build` scripts one after another.

## Running / deploying

At the repository's root there is a `deploy` script for both Bash and PowerShell. It calls `docker compose up` for DTU Pay's compose file. This starts all of the containers making up our DTU Pay service.

## Testing 

### Service tests

Every microservice project has a `test` script for both Bash and PowerShell. This calls `mvn test`, this executes their service tests. One note is that when calling `mvn package` that also starts the testing phase, meaning the service are also executed when building. However calling the `test` script skips the additional phases that the `mvn package` command has, as well as the `Docker build` command.

### End-to-end tests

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