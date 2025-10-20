package intellux.demo.core.usecase

interface UseCase<I, O> {
  fun execute(input: I): O
}