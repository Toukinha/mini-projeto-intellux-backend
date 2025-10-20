package intellux.demo.core.repository

interface GPTClientInterface {
  fun chat(prompt: String): String
}