package SingleCycle
import chisel3._
import chisel3.tester._
import org.scalatest.FreeSpec
import chisel3.experimental.BundleLiterals._
import scala.util.Random
/**
  * This is a trivial example of how to run this Specification
  * From within sbt use:
  * {{{
  * testOnly gcd.GCDSpec
  * }}}
  * From a terminal shell use:
  * {{{
  * sbt 'testOnly gcd.GCDSpec'
  * }}}
  * Testing from mill:
  * {{{
  * mill %NAME%.test.testOnly gcd.GCDSpec
  * }}}
  */
  class BranchControlTestGate extends FreeSpec with ChiselScalatestTester  {
  "Testing BranchControl"  in {
    test(new BranchControl) { c =>
    
      val rand = new Random()

      // Run 20 random tests
      for (_ <- 0 until 20) {
        val fnct3  = rand.nextInt(8)          // 0–7
        val arg_x  = BigInt(32, rand)         // random 32-bit unsigned
        val arg_y  = BigInt(32, rand)
        val branch = rand.nextBoolean()

        // Poke values
        c.io.fnct3.poke(fnct3.U)
        c.io.arg_x.poke(arg_x.U)
        c.io.arg_y.poke(arg_y.U)
        c.io.branch.poke(branch.B)

        // Compute expected in Scala
        val expected =
          if (!branch) false
          else {
            fnct3 match {
              case 0 => arg_x == arg_y                                // BEQ
              case 1 => arg_x != arg_y                                // BNE
              case 4 => (arg_x.toInt < arg_y.toInt)                   // BLT (signed)
              case 5 => (arg_x.toInt >= arg_y.toInt)                  // BGE (signed)
              case 6 => (arg_x < arg_y)                               // BLTU
              case 7 => (arg_x >= arg_y)                              // BGEU
              case _ => false
            }
          }

        // Expect
        c.io.br_taken.expect(expected.B,
          s"FAILED: fnct3=$fnct3, x=$arg_x, y=$arg_y, branch=$branch, expected=$expected")
      }
    }
  }
}
