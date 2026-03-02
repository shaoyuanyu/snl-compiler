# SNL-Compiler
用 kotlin 编写的 SNL 编译器，用于将 SNL 代码编译为 MIPS 程序。

## SNL-Compiler 架构
主要包含以下组件：
- 词法分析器 Lexer
- 语法分析器 Parser
- 语义分析器
- 目标代码生成器

## 关于 SNL
SNL (Small Nested Language) 是一种自行定义的教学模型语言，它是一种类似Pascal的”高级”程序设计语言。
包括这些数据类型：整型、字符型，数组、记录。
过程允许嵌套定义，允许递归调用。

### SNL 的程序结构
```
# 程序头
program pp

# 声明部分
var   integer  v1;  # 类型声明
char  c;            # 变量声明

procedure f();      # 过程声明
begin
    v1 :=2
End

# 程序体部分
Begin
  f();
  write(v1)
end.
```

### SNL 的文法（上下文无关文法）
```
# 总程序
Program             ::= ProgramHead DeclarePart ProgramBody

# 程序头
ProgramHead         ::= PROGRAM ProgramName
ProgramName         ::= ID

# 程序声明
DeclarePart         ::= TypeDec VarDec ProcDec

# 类型声明
TypeDec             ::= ε
                        | TypeDeclaration
TypeDeclaration     ::= TYPE TypeDecList
TypeDecList         ::= TypeId = TypeName; TypeDecMore
TypeDecMore         ::= ε
                        | TypeDecList
TypeId              ::= ID

# 类型
TypeName            ::= BaseType
                        | StructureType
                        | ID
BaseType            ::= INTEGER
                        | CHAR
StructureType       ::= ArrayType
                        | RecType
ArrayType           ::= ARRAY [low..top] OF BaseType
Low                 ::= INTC
Top                 ::= INTC
RecType             ::= RECORD FieldDecList END
FieldDecList        ::= BaseType IdList; FieldDecMore
                        | ArrayType IdList; FieldDecMore
FieldDecMore        ::= ε
                        | FieldDecList
IdList              ::= ID IdMore
IdMore              ::= ε
                        | , IdList

# 变量声明
VarDec              ::= ε
                        | VarDeclaration
VarDeclaration      ::= VAR VarDecList
VarDecList          ::= TypeName VarIdList; VarDecMore
VarDecMore          ::= ε
                        | VarDecList
VarIdList           ::= id VarIdMore
VarIdMore           ::= ε
                        | , VarIdList

# 过程声明
ProcDec             ::= ε
                        | ProcDeclaration
ProcDeclaration     ::= PROCEDURE ProcName (ParamList); ProcDecPart ProcBody ProcDecMore
ProcDecMore         ::= ε
                        | ProcDeclaration
ProcName            ::= ID

# 参数声明
ParamList           ::= ε
                        | ParamDecList
ParamDecList        ::= Param ParamMore
ParamMore           ::= ε
                        | ; ParamDecList
Param               ::= TypeName FormList
                        | VAR TypeName FormList
FormList            ::= ID FidMore
FidMore             ::= ε
                        | , FormList

# 过程中的声明部分
ProcDecPart         ::= DeclarePart

# 过程体
ProcBody            ::= ProgramBody

# 主程序体
ProgramBody         ::= BEGIN StmList END

# 语句序列
StmList             ::= Stm StmMore
StmMore             ::= ε
                        | ; StmList

# 语句
Stm                 ::= ConditionalStm
                        | LoopStm
                        | InputStm
                        | OutputStm
                        | ReturnStm
                        | ID AssCall
# 因为赋值语句和函数调用语句的开始部分都是标识符，所以将赋值语句和调用语句写在一起
AssCall             ::= AssignmentRest
                        | CallStmRest

# 赋值语句
AssignmentRest      ::= VariMore := Exp

# 条件语句
ConditionalStm      ::= IF RelExp THEN StmList ELSE StmList FI

# 循环语句
LoopStm             ::= WHILE RelExp DO StmList ENDWH

# 输入语句
InputStm            ::= READ (Invar)
Invar               ::= ID

# 输出语句
OutputStm           ::= WRITE(Exp)

# 返回语句
ReturnStm           ::= RETURN(Exp)

# 过程调用语句
CallStmRest         ::= (ActParamList)
ActParamList        ::= ε
                        | Exp ActParamMore
ActParamMore        ::= ε
                        | , ActParamList

# 条件表达式
RelExp              ::= Exp OtherRelE
OtherRelE           ::= CmpOp Exp

# 算术表达式
Exp                 ::= Term OtherTerm
OtherTerm           ::= ε
                        | AddOp Exp

# 项
Term                ::= Factor OtherFactor
OtherFactor         ::= ε
                        | MultOp Term

# 因子
Factor              ::= (Exp)
                        | INTC
                        | Variable
Variable            ::= ID VariMore
VariMore            ::= ε
                        | [Exp]
                        | .FieldVar
FieldVar            ::= ID FieldVarMore
FieldVarMore        ::= ε
                        | [Exp]
CmpOp               ::= <
                        | =
AddOp               ::= +
                        | -
MultOp              ::= *
                        | /
```

### 测试代码 1
```SNL
program bubble
var integer i,j,num;
    array [1..20] of integer a;
procedure q(integer num);
var integer i,j,k;
    integer t;
begin
    i:=1;
    while i < num do
        j:=num-i+1;
        k:=1;
        while k<j do
            if a[k+1] < a[k]
                then
                    t:=a[k];
                    a[k]:=a[k+1];
                    a[k+1]:=t
                else temp:=0
            fi;
            k:=k+1
        endwh;
        i:=i+1
    endwh
end

begin
    read(num);
    i:=1;
    while i<(num+1) do
        read(j);
        a[i]:=j;
        i:=i+1
    endwh;
    q(num);
    i:=1;
    while i<(num+1) do
        write(a[i]);
        i:=i+1
    endwh
end
```

### 测试代码 2
```SNL
PROGRAM TestProgram

TYPE
  MyArray = ARRAY [1..10] OF INTEGER;
  MyRec = RECORD
    INTEGER field1, field2;
    CHAR field3;
  END;
  IntAlias = INTEGER;
  RecWithArray = RECORD
    ARRAY [1..3] OF INTEGER arr;
    CHAR ch;
  END;

VAR
  INTEGER a, b;
  MyArray c;
  MyRec d;
  IntAlias e;
  RecWithArray f;
  CHAR g, h;

PROCEDURE Proc1(VAR INTEGER x; CHAR y; INTEGER z);
  TYPE
    LocalArray = ARRAY [0..5] OF CHAR;
  VAR
    LocalArray localVar;
    INTEGER m, n;
  BEGIN
    localVar[0] := y;
    x := x + z;
    IF x < 10 THEN
      READ(x)
    ELSE
      WRITE(x)
    FI;
    m := 5;
    n := m * 2
  END

PROCEDURE Proc2(RecWithArray param1; VAR MyRec param2);
  BEGIN
    param1.arr[2] := 5 * (3 + 2);
    param2.field1 := param1.arr[2] / 5;
    WRITE(param1.arr[2]);
    WRITE(param2.field1)
  END

PROCEDURE Proc3();
  BEGIN
    WRITE(a)
  END

BEGIN
  a := 10;
  b := a * 2;
  g := XYZ;
  h := YYY;
  d.field1 := 5;
  d.field2 := d.field1 + a;
  d.field3 := g;
  f.arr[1] := 20;
  f.ch := h;
  
  IF a < b THEN
    Proc1(a, g, b)
  ELSE
    Proc2(f, d)
  FI;
  
  WHILE 0 < d.field2 DO
    Proc3();
    d.field2 := d.field2 - 1
  ENDWH;
  
  READ(a);
  WRITE(e + 10);
  RETURN(e + a)
END
```
