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

val imm_val = Wire(UInt(32.W))
imm_val := MuxLookup(instruction(6,0), 0.U, Seq(
"b0010011".U -> immGen.io.iimmd_se,  // I-type (ADDI, etc.)
"b0000011".U -> immGen.io.iimmd_se,  // Load
"b0100011".U -> immGen.io.simmd_se,  // S-type (SW)
"b1100011".U -> immGen.io.sbimmd_se, // Branch (BEQ, BNE)

))

// --------------------------------------------
// 6. ALU CONTROL
// --------------------------------------------
AluCtrl.io.aluOp  := control.io.alu_op
AluCtrl.io.funct3 := instruction(14,12)
AluCtrl.io.funct7 := instruction(31,25)   // corrected
AluCtrl.io.opcode := instruction(6,0)

// --------------------------------------------
// 7. ALU INPUTS
// --------------------------------------------
val alu_in2 = Mux(control.io.alu_src, imm_val, regFile.io.read_data_2)
alu.io.in_A := regFile.io.read_data_1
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
// 9. WRITE-BACK
// --------------------------------------------
val write_back = Mux(control.io.mem_to_reg, dmem.io.data_out, alu.io.out)
regFile.io.write_data := write_back

// --------------------------------------------
// 10. BRANCH CONTROL + NEXT PC
// --------------------------------------------
branchCtl.io.fnct3  := instruction(14,12)
branchCtl.io.branch := control.io.branch
branchCtl.io.arg_x  := regFile.io.read_data_1
branchCtl.io.arg_y  := regFile.io.read_data_2

val branch_target = pc.io.pc_out + immGen.io.sbimmd_se
val next_pc = Mux(branchCtl.io.br_taken, branch_target,
              Mux(control.io.jump === 1.U, pc.io.pc_out + immGen.io.ujimmd_se,
                  pc.io.pc_out4))

pc.io.in := next_pc

// --------------------------------------------
// 11. DEBUG PRINTS
// --------------------------------------------
printf(p"PC: ${Hexadecimal(pc.io.pc_out)} | Instr: ${Hexadecimal(instruction)} | ALUOut: ${Hexadecimal(alu.io.out)} | MemData: ${Hexadecimal(dmem.io.data_out)} | WB: ${Hexadecimal(write_back)}\n")
printf(p"PC=${pc.io.pc_out} | imm_val=${Hexadecimal(imm_val)} | alu_in2=${Hexadecimal(alu_in2)} | reg_write=${control.io.reg_write}\n")
}
