package SingleCycle

import chisel3._
import chisel3.util._

class TOP extends Module {
  val io = IO(new Bundle {
    val reg_out = Output(UInt(32.W))   
    val alu_out = Output(UInt(32.W))
    val pc_out  = Output(UInt(32.W))
    
  })

// --------------------------------------------
// 1. MODULE INSTANTIATION
// --------------------------------------------
val pc        = Module(new Pc)
val imem      = Module(new InstrucMem)
val control   = Module(new ControlUnit)
val regFile   = Module(new RegFile)
val immGen    = Module(new IMME)
val alu       = Module(new ALU)
val AluCtrl   = Module(new AluControl)
val branchCtl = Module(new BranchControl)
val dmem      = Module(new DataMem(Parameters(32, 32)))
val jalr      = Module(new JALR)

// --------------------------------------------
// 2. INSTRUCTION FETCH
// --------------------------------------------
imem.io.addr := pc.io.pc_out
val instruction = imem.io.inst
io.pc_out := pc.io.pc_out

// --------------------------------------------
// 3. CONTROL UNIT
// --------------------------------------------
control.io.opcode := instruction(6,0)

// --------------------------------------------
// 4. REGISTER FILE
// --------------------------------------------
regFile.io.read_reg_1 := instruction(19,15)
regFile.io.read_reg_2 := instruction(24,20)
regFile.io.des_reg    := instruction(11,7)
regFile.io.reg_write  := control.io.reg_write
io.reg_out := regFile.io.read_data_1

// --------------------------------------------
// 5. IMMEDIATE GENERATOR
// --------------------------------------------
immGen.io.instr := instruction
immGen.io.pc    := pc.io.pc_out

val imm_val = MuxLookup(instruction(6,0), 0.U, Seq(
    "b0010011".U -> immGen.io.iimmd_se,  // I-type
    "b0000011".U -> immGen.io.iimmd_se,  // Load
    "b0100011".U -> immGen.io.simmd_se,  // S-type
    "b1100011".U -> immGen.io.sbimmd_se, // Branch
    "b0110111".U -> immGen.io.uimmd_se,  // LUI
    "b0010111".U -> immGen.io.uimmd_se,  // AUIPC
    "b1100111".U -> immGen.io.iimmd_se,  // JALR
    "b1101111".U -> immGen.io.ujimmd_se  // JAL
  ))

// 6. ALU CONTROL
AluCtrl.io.aluOp  := control.io.alu_op
AluCtrl.io.funct3 := instruction(14,12)
AluCtrl.io.funct7 := instruction(31,25)   
AluCtrl.io.opcode := instruction(6,0)

// --------------------------------------------
// 7. ALU INPUTS
// --------------------------------------------
val alu_in2 = Mux(control.io.alu_src, imm_val, regFile.io.read_data_2)

// CORRECT: Use the Opcode object you already created!
alu.io.in_A := Mux(instruction(6,0) === Opcode.AUIPC, pc.io.pc_out, regFile.io.read_data_1)
alu.io.in_B := alu_in2
alu.io.alu_Op := AluCtrl.io.aluCtrl
alu.io.pc := pc.io.pc_out
io.alu_out := alu.io.out

// --------------------------------------------
// 8. DATA MEMORY
// --------------------------------------------
dmem.io.addr    := alu.io.out
dmem.io.data_in := regFile.io.read_data_2
dmem.io.wr_en   := control.io.mem_write


// --------------------------------------------
// 9. WRITE-BACK (Updated for LUI and JAL/JALR)
// --------------------------------------------
val write_back = MuxCase(alu.io.out, Seq(
    (control.io.mem_to_reg) -> dmem.io.data_out,
    (instruction(6,0) === "b0110111".U) -> imm_val,    
    (control.io.jump) -> pc.io.pc_out4                 
))

regFile.io.write_data := write_back

// --------------------------------------------
// 10. JALR MODULE CONNECTION
// --------------------------------------------
jalr.io.rs1     := regFile.io.read_data_1
jalr.io.immd_se := immGen.io.iimmd_se

// --------------------------------------------
// 11. BRANCH CONTROL + NEXT PC
// --------------------------------------------
branchCtl.io.fnct3  := instruction(14,12)
branchCtl.io.branch := control.io.branch
branchCtl.io.arg_x  := regFile.io.read_data_1
branchCtl.io.arg_y  := regFile.io.read_data_2

  val branch_target = pc.io.pc_out + immGen.io.sbimmd_se
  val jal_target = pc.io.pc_out + immGen.io.ujimmd_se
  val jalr_target = jalr.io.jalr_out  // Use JALR module output
  
  val jump_target = Mux(instruction(6,0) === "b1100111".U, jalr_target, jal_target)
  
  val next_pc = Mux(branchCtl.io.br_taken, branch_target,
                Mux(control.io.jump, jump_target,
                    pc.io.pc_out4))
  
  pc.io.in := next_pc



}