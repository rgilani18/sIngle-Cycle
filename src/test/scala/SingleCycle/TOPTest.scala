package SingleCycle
import chisel3._
import org.scalatest._
import chiseltest._

class TOPTest extends FreeSpec with ChiselScalatestTester{
    "top test " in {
    test(new TOP) { dut =>
  for (cycle <- 0 until 100) {
    // Print PC value
    val pc = dut.io.pc_out.peek().litValue.toInt
    println(f"Cycle $cycle: PC = 0x$pc%08X")
    
    // Step clock
    dut.clock.step(1)
  }
}
    }}