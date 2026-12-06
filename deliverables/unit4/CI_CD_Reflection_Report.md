# CI/CD Reflection Report: Secure IT Support Ticket Classification and Routing System

## 1. Introduction and Definition of CI/CD

Continuous integration (CI) means bringing code changes into a shared codebase frequently and running a repeatable build and automated tests after integration. A failing check gives developers evidence while a change is still small enough to investigate. Fowler (2024) emphasizes a version-controlled mainline, self-testing builds, and prompt repair of broken builds. Continuous delivery extends this discipline so that a tested change is ready for release, with a person able to approve the production step. Continuous deployment goes further: each change that passes the pipeline is released automatically. The two meanings of “CD” should be stated clearly because a passing test does not itself deploy an application (Red Hat, 2025). For modern engineering, CI/CD makes integration a routine, visible process and gives teams a more reliable basis for releasing software. It also helps prevent one developer’s environment from becoming the only place where the software works.

## 2. Automation Tools and Technologies

GitHub Actions fits this capstone because the source repository is hosted on GitHub and workflows can run on pushes or pull requests. A workflow contains jobs and steps; separate jobs can check the Java backend and Python classifier in parallel (GitHub, n.d.). I configured a workflow with Java 21 and Maven `verify` in one job and Python 3.12 and pytest in another. Those commands have passed locally, but the workflow has not been pushed or executed by a GitHub runner, so I cannot report a green remote CI result. Other tools would be reasonable in different environments. Jenkins stores its pipeline definition in a version-controlled `Jenkinsfile` and supports extensible, staged delivery processes (Jenkins, n.d.). GitLab CI/CD uses `.gitlab-ci.yml` and runners to execute jobs after branch or merge-request events (GitLab, n.d.). Azure Pipelines combines build, test, and delivery automation within Azure DevOps (Microsoft, 2026). I would choose among them based on repository location, team operations, hosting constraints, and the review controls needed for a release.

## 3. Impact on Collaboration, Integration, and Delivery

Automated checks give collaborators a common answer to “does this change still build and pass the agreed tests?” before a merge. Smaller changes and quick feedback make it easier to locate a regression than a large integration at the end of a project. Fowler (2024) links frequent integration with less time spent resolving integration problems. A pull request can show both test results and the code change to reviewers; the tests inform review but do not replace judgment. This matters in a ticket system, where a route may affect access and response handling. Tests should cover denied access, redaction, and safe fallback as well as successful requests. A release gate can then require a human to review those results and approve a deployment. GitHub Actions supports event-triggered workflows and separate jobs, but a team still has to configure branch protections, maintain dependencies, and investigate failed or flaky tests (GitHub, n.d.). Reliable delivery is therefore a combination of automation and disciplined response to its feedback. Faster delivery is a possible result of shorter feedback cycles; it is not a measured outcome of this prototype.

## 4. Applying CI/CD to My Capstone Project

My prototype has a Java 21 Spring Boot REST API with SQLite persistence and a Python FastAPI classification service. The classifier returns an explicitly labeled fixed mock prediction; it is not a trained model. The Java service accepts synthetic tickets, limits requester access, redacts a sample credential, and allows an agent to review or override a recommendation. If classification is unavailable or times out, it saves the ticket for manual classification instead of assigning a team silently. These behaviors are important acceptance checks for my pipeline because a successful build alone would not establish a safe ticket lifecycle.

Locally, Maven `verify` passed three Java tests and packaged the application. Pytest passed four Python tests. A synthetic run through both services showed a mock recommendation, human override and audit event, requester access denial, and recovery to manual review when the classifier stopped. A separate timeout check also saved a ticket for manual review. These results support the tested paths only; they do not establish trained-model accuracy, production security, or performance under load. My GitHub Actions file is configured to run the same two test commands on relevant pushes and pull requests, but it has no observed remote run and no deployment job. I would first commit and run the workflow, then inspect and fix any runner-specific failures before treating it as a dependable merge check.

For a later delivery stage, I would build versioned artifacts, verify the two services together in a repeatable environment, and keep a manual approval gate before any release. The repository includes Docker Compose instructions, but I have not run them because Docker is unavailable in this environment. A future trained classifier would also need evaluation and version tracking so that a passing software test cannot be mistaken for adequate routing quality. I would keep synthetic test data in CI and avoid storing real support tickets or secrets in the repository. This sequence reflects the difference between a locally tested prototype, an operating CI pipeline, and an approved deployment process.

## 5. Conclusion

CI/CD provides a repeatable path from a code change to evidence that a release can be considered. For this capstone, the immediate value is checking both services and the ticket safety rules whenever changes are integrated. The local tests and workflow configuration are a useful start, while a real GitHub run and a controlled release path remain next steps. I would preserve human review of ticket routing and deployment decisions as the prototype matures. Automation should make those decisions better informed, with failures visible early and the evidence available to the people responsible for approving change.

## References

Fowler, M. (2024, January 18). *Continuous integration*. https://martinfowler.com/articles/continuousIntegration.html

GitHub. (n.d.). *Understanding GitHub Actions*. GitHub Docs. https://docs.github.com/en/actions/get-started/understand-github-actions

GitLab. (n.d.). *CI/CD pipelines*. GitLab Docs. https://docs.gitlab.com/ci/pipelines/

Jenkins. (n.d.). *Pipeline*. Jenkins User Documentation. https://www.jenkins.io/doc/book/pipeline/

Microsoft. (2026, June 22). *What is Azure Pipelines?* Microsoft Learn. https://learn.microsoft.com/en-us/azure/devops/pipelines/get-started/what-is-azure-pipelines?view=azure-devops

Red Hat. (2025, June 10). *What is CI/CD?* https://www.redhat.com/en/topics/devops/what-is-ci-cd
