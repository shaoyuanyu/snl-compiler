fun main() {
    val input0 = """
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
    """.uppercase().trimIndent()

    val input = """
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
          
          WRITE(e);
          RETURN(e + a)
        END
    """.uppercase().trimIndent()

    val lexer = Lexer(input)

    val parser = Parser(lexer)

    try {
        val astRoot = parser.parse()
        println("\nParsing completed successfully!")
        print(astRoot.toTreeString())
    } catch (e: Exception) {
        println("\nParsing failed: ${e.message}")
    }
}