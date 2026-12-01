import java.util.Scanner;

public class A2 {
     public static void main(String[] args) {
        int[] a = new int[9877];
        int i, pq, p, q, times = 0;
       
        for(int k=0;k<1023;k++){
            a[k] = 1;
        }
         for (int k = 1023; k < a.length; k++) {
            if (check_4(k) == 1) {
                a[k] = 1;
            }
        }
        System.out.println("想一個四個數字都不重複的四位數");
        while (true) {
            i = pick(a);
            if (i == -1) {
                System.out.println("沒有符合數字，可前面某一次A、B回答有錯");
                break;
            }
            times++;
            System.out.printf("第 %d 次猜測：%d\n", times, i);
            pq = input_answer();
            p = pq / 10;
            q = pq % 10;
            if (p == 4 && q == 0) {
                System.out.printf("答案是%d，共猜了%d 次\n", i, times);
                break;
            }
            filter(a, i, pq);
        } 
        
    }
    public static int pick(int[] a){
        for (int i = 0; i < a.length; i++) {
            if (a[i] != 1) {
                return i;
            }
        }
        return -1;
    }
    public static void filter(int[] a,int guess,int pq){
         int[] x = new int[4];
        int[] y = new int[4];
        cut(guess, y);
        for (int k = 0; k < a.length; k++) {
            if (a[k] == 0) {
                cut(k, x);
                if (compare(x, y) != pq) {
                    a[k] = 1;
                }
            }
        }
    }
     public static int check_4(int x) {
        int[] a=new int[4];
        int[] b=new int[4];
        
        int flag ;
        cut(x,a);
        cut(x,b);
        return  repate(a,b) ;

    }

    public static void cut(int x,int[] a) {
          a[3] = x / 1000;        
          a[2] = (x / 100) % 10;  
          a[1]= (x / 10) % 10;   
          a[0]= x % 10; 
    }
    public static int repate(int[] a,int[] b) {
         int flag=0;
            for(int i=0;i<a.length;i++){ 
                for(int j=0;j<b.length;j++){
                    if(i!=j){
                        if(a[i]==b[j]){
                            flag = 1 ;
                        }
                    
                    }
                }
            }
            return flag;
    }
    public static int input_answer() {
        int p,q;
        Scanner sc=new Scanner(System.in);
        System.out.print("A= ");
        p=sc.nextInt();
        System.out.print("B= ");
        q=sc.nextInt();
        return p*10+q;
    }
    public static int compare(int[] a,int[] b) {
        int p=0,q=0;
        for(int i=0;i<a.length;i++){ //a[]
            for(int j=0;j<b.length;j++){ //b[]
                if(a[i]==b[j]){
                    if(i==j){
                        p++;
                    }
                    else{
                        q++;
                    }
                }
            }
        }
        return p*10+q;
    }
}

/*
    AI協作過程
    1.
        為什麼第一次就沒有符合數字，可回答是前面某一次A、B回答有錯
        主要問題是 filter 的參數順序寫反了：
        filter(a, i, pq);
        正確應該改成：
        public static void filter(int[] a, int guess, int pq) 
    2.
        猜數字思路是先去掉0開頭跟重複的數字,最大9876,最小1023,隨便機器猜一個數後回答xayb 再根據符合 第一個猜的數 xayb的數字 去 去掉不符合的數字,再直到猜到正確答案是這樣?
        ## 猜數字的核心想法：刪去法

電腦不是亂猜，而是：
1. 先列出**所有可能的答案**
2. 猜一個，聽你回答幾 A 幾 B
3. **刪掉不可能的**：如果某個數字是答案，拿它跟剛才猜的數字比，結果應該要剛好等於你的回答；對不上的就刪掉
4. 從剩下的再猜一個，重複到猜中

要做到這件事，需要三個能力：**會算幾 A 幾 B、會列出所有候選、會刪掉不符合的**。你這三週剛好各練了一塊。

## 11/03：學會「算幾 A 幾 B」

- **A1**：讓人輸入 A、B，合併成 `A×10+B` 一個整數
- **A2**：寫出 `cut()` 拆位數、`compare()` 比較兩個數字是幾 A 幾 B

**還差什麼：** 只能比對兩個寫死的數字（5319 和 9345），還不會拿來猜。

這週做出了整個遊戲的**裁判**：任何兩個數字丟給 `compare()`，它就告訴你幾 A 幾 B。

## 11/10：學會「列出所有候選」

- **A2**：開 `number[9877]`，把小於 1023 和有重複數字的都設成 1，剩下的 0 就是所有合法答案

**還差什麼：** `repate()` 寫成了 `i==j`，結果每個數字都被判定成有重複，全部被刪光，什麼都印不出來。改成 `i!=j` 就正確了，會剩下 4536 個。

這週做出了**候選名單**。

## 11/17：學會「刪掉不符合的」

- **A1**：電腦想好答案 1023，你輸入幾 A 幾 B，程式在 5 個候選數字裡印出跟 1023 比也剛好是那個結果的。這就是刪去法的核心判斷。
- **A2**：更進一步，用迴圈輪流拿候選數字來猜，對不上的設成 1。**已經很接近完整遊戲了。**

**還差什麼：**
- 候選只有寫死的 5 個，沒有接上 11/10 的 4536 個
- 不會判斷 4A0B 就停下來
- 迴圈是「每個數字輪一次」，而不是「刪完後從剩下的再挑」

## 11/24：把三塊拼起來

| 遊戲需要 | 用的是 |
|---|---|
| 候選名單 | 11/10 的 `number[9877]` + `check_4()`（修好 bug） |
| 挑一個來猜 | 11/17 A2 的「找 ≠1 的」→ 寫成 `pick()` |
| 人回答幾A幾B | 11/03、11/17 的 `input_answer()` |
| 刪掉不符合的 | 11/17 的比對邏輯 → 寫成 `filter()`，裁判是 11/03 的 `compare()` |
| 重複到猜中 | 白板上的 `while` 迴圈 + 4A0B 就 `break` |

**一句話總結：11/03 做裁判，11/10 做名單，11/17 做刪除，11/24 用 while 迴圈把它們串成一場完整的遊戲。**
*/