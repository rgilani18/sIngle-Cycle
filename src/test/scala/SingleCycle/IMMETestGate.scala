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
  class IMMETestGate extends FreeSpec with ChiselScalatestTester  {
  "Testing  IMMEDIATE GENERATOR"  in {
    test(new IMME) {dut =>

      // Define instruction lists (hex encodings)
      val IType = Seq(
        "h00A00293".U(32.W), // addi x5, x0, 10
        "h0032E313".U(32.W), // ori x6, x5, 3
        "h0002A383".U(32.W)  // lw x7, 0(x5)
      )

      val SType = Seq(
        "h00532023".U(32.W), // sw x5, 0(x6)
        "h00532223".U(32.W), // sh x5, 4(x6)
        "h00532423".U(32.W)  // sb x5, 8(x6)
      )

      val SBType = Seq(
        "h00628463".U(32.W), // beq
        "h00629463".U(32.W), // bne
        "h0062C463".U(32.W)  // blt
      )

      val UType = Seq(
        "h12345037".U(32.W), // lui
        "h00010297".U(32.W)  // auipc
      )

      val UJType = Seq(
        "h000000EF".U(32.W), // jal x1, 0
        "h0000006F".U(32.W)  // jal x0, 0
      )

      val allInstructions = IType ++ SType ++ SBType ++ UType ++ UJType

      // Run 10 random tests
      for (_ <- 0 until 10) {
        val randInst = allInstructions(Random.nextInt(allInstructions.length))

        // Give some random PC (e.g., 0x100, 0x200...)
        val randPC = (Random.nextInt(16) * 4)

        // Poke instruction + PC
        dut.io.instr.poke(randInst)
        dut.io.pc.poke(randPC.U)

        dut.clock.step(1)

        // For now: just print the decoded immediates
        println(f"\n✅ Tested instr=0x${randInst.litValue}%08X, PC=0x$randPC%X")
        println(f"  I-immediate  = 0x${dut.io.iimmd_se.peek().litValue}%08X")
        println(f"  S-immediate  = 0x${dut.io.simmd_se.peek().litValue}%08X")
        println(f"  SB-immediate = 0x${dut.io.sbimmd_se.peek().litValue}%08X")
        println(f"  U-immediate  = 0x${dut.io.uimmd_se.peek().litValue}%08X")
        println(f"  UJ-immediate = 0x${dut.io.ujimmd_se.peek().litValue}%08X")
      }
    }
  }
}