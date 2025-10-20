package intellux.demo

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class IntelluxApplication

fun main(args: Array<String>) {
	runApplication<IntelluxApplication>(*args)
}
