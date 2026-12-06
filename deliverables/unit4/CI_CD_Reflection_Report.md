# CI/CD Reflection Report: Secure IT Support Ticket Classification and Routing System

## 1. Introduction and Definition of CI/CD

Continuous integration (CI) means adding code changes to a shared codebase often and running a repeatable build and automated tests after each integration. A failed check gives developers feedback while the change is still small enough to investigate. Fowler (2024) emphasizes a version-controlled mainline, self-testing builds, and prompt repair of broken builds. Continuous delivery extends this practice: tested software remains ready for release, but a person can approve when it goes to production. Continuous deployment goes further and releases each change automatically after the required checks pass. These two meanings of “CD” matter because passing tests alone does not deploy an application (Red Hat, 2025a). In modern engineering, CI/CD makes integration visible and routine. It gives a team shared evidence for release decisions and reduces dependence on one developer’s machine.

## 2. Automation Tools and Technologies

GitHub Actions fits this capstone because its source is on GitHub. A workflow can respond to pushes and pull requests, with separate jobs for the Java backend and Python classifier (GitHub, n.d.). My workflow uses Java 21 and Maven verify in one job and Python 3.12 and pytest in another. It contains no deployment job. GitHub showed a green status after my push, but I have not saved or reviewed its remote job logs, so the detailed runner result remains unverified here. Other tools suit different settings. Jenkins defines an extensible pipeline in a version-controlled Jenkinsfile (Jenkins, n.d.). GitLab CI/CD uses .gitlab-ci.yml and runners to execute jobs after branch or merge-request events (GitLab, n.d.). Azure Pipelines combines build, test, and delivery automation within Azure DevOps (Microsoft, 2026). I would choose a tool based on where the code lives, who maintains the runners, and what review controls a release needs.

## 3. Impact on Collaboration, Integration, and Delivery

Automated checks give reviewers a consistent answer to a practical question: does the proposed change still build and pass the agreed tests? If a Java change breaks the API contract expected by Python, a shared integration test could reveal the problem before a merge. Today, my two jobs check their own services; a cross-service CI test is still planned. Smaller changes also make a failure easier to trace than a large integration at the end of a project. Fowler (2024) connects frequent integration with less time lost to integration problems.

CI also gives backend, classifier, and operations contributors a common place to see failures. Red Hat (2025b) describes DevOps as frequent communication between development and operations, supported by automation and feedback. In this project, a reviewer can check code and test results together, while an operations contributor can flag a deployment or configuration concern. Running the same commands locally and in CI should reduce differences between development environments, although I have not tested every environment. Checks for denied access, redaction, and manual fallback are especially useful for a ticket system. Human review remains necessary because tests cannot decide whether a release is appropriate. Shorter feedback cycles can support safer, more frequent releases; this prototype has no measured delivery-speed improvement.

## 4. Applying CI/CD to My Capstone Project

My prototype has a Java 21 Spring Boot REST API with SQLite persistence and a Python FastAPI classification service. The classifier returns a fixed NETWORK prediction labeled MOCK_FIXED_NETWORK; it is not a trained model. The Java service accepts synthetic tickets, limits requester access, redacts a sample credential, and lets an agent confirm or override the recommendation. When classification fails or times out, it saves the ticket for manual review without assigning a team. These are useful pipeline checks because a successful build alone would not prove that routing is safe.

The local evidence is concrete. Maven verify passed three Java tests and packaged the application; pytest passed four Python tests. A local run through Spring Boot and FastAPI showed ticket creation, a mock recommendation, requester access denial, an agent override, and an audit event. Stopping the classifier led to a saved manual-review ticket. A separate delayed local stub showed timeout fallback. In a later live check, I created a PENDING_REVIEW ticket and changed its final category from the mock NETWORK suggestion to HARDWARE; the team became HARDWARE_SUPPORT. These checks cover tested paths only. They do not establish trained-model quality, production security, or performance under load.

My intended delivery path starts when a developer pushes a change or opens a pull request. The configured GitHub Actions jobs run the Java build and JUnit tests and, independently, the Python pytest suite. I still need to inspect the remote job logs and add a test that runs both services together in CI. Later stages could build versioned artifacts and validate them in a staging environment before release. Docker Compose is present for local setup, but I have not run it in the reported environment. Production deployment would require explicit human approval. Support tickets can contain sensitive details, so an automatic production release would be a poor choice without stronger security checks and operational evidence. That is continuous delivery with an approval gate, not continuous deployment (Red Hat, 2025a). I would keep CI data synthetic and evaluate a future trained classifier separately from software build success.

## 5. Conclusion

CI/CD provides a repeatable way to move from a code change to evidence for a release decision. In my capstone, the current value is checking the Java and Python services and the ticket safety rules as the code changes. Local tests and the workflow are in place, while cross-service CI testing, staging, and a controlled release process are future work. I would keep human review for both ticket routing and production deployment. Automation should make those decisions better informed by showing failures early, not remove the responsibility to review them.

## References

Fowler, M. (2024, January 18). *Continuous integration.* https://martinfowler.com/articles/continuousIntegration.html

GitHub. (n.d.). *Understanding GitHub Actions.* GitHub Docs. https://docs.github.com/en/actions/get-started/understand-github-actions

GitLab. (n.d.). *CI/CD pipelines.* GitLab Docs. https://docs.gitlab.com/ci/pipelines/

Jenkins. (n.d.). *Pipeline.* Jenkins User Documentation. https://www.jenkins.io/doc/book/pipeline/

Microsoft. (2026, June 22). *What is Azure Pipelines?* Microsoft Learn. https://learn.microsoft.com/en-us/azure/devops/pipelines/get-started/what-is-azure-pipelines?view=azure-devops

Red Hat. (2025a, June 10). *What is CI/CD?* https://www.redhat.com/en/topics/devops/what-is-ci-cd

Red Hat. (2025b, April 29). *What is DevOps?* https://www.redhat.com/en/topics/devops/what-is-devops
