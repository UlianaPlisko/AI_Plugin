# Status: Archived 

No longer maintained

# LLM Integration Plugin Template

<!-- Plugin description -->
**LLM Integration Plugin Template** is a repository that provides a template for creation of plugins accessing LLMs from
IntelliJ-based IDEs.
<!-- Plugin description end -->

### Table of contents

- [Getting started](#getting-started)

## Getting started

- Sign up for OpenAI at https://beta.openai.com/signup
- Get your OpenAI API key
- Go to Settings | Tools | Large Language Models and enter your API key in the "OpenAI Key" field. If you are a member
  of only one organization, leave the "OpenAI Organization" field empty
- Select a code fragment, press Alt-Enter and select "apply custom edit" intention
- Write an instruction for the LLM and wait for the result

## Testing the Functionality

### Using Mock Requests
To test the plugin without a real OpenAI API key, you can enable mock requests:
1. Go to `Shift+Shift` (Search Everywhere)
2. Type `Registry...` and open it
3. Find and enable `llm.for.code.enable.mock.requests`
4. Now, the AI actions will use mock data instead of calling the OpenAI API.

### Running Automated Tests
The project includes unit tests that verify action availability and the mock request mechanism.
You can run them using Gradle:
```bash
./gradlew test
```
The tests are located in `src/test/kotlin/com/intellij/ml/llm/template/actions/`.
