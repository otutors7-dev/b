using System.Diagnostics;

namespace TestThread2
{
    internal class Program
    {
        static void Main(string[] args)
        {
            #region Implicit Parallel Programming


            #region Parallel For / ForEach
            //Elapsed Ticks : SIngle Thread , Single CPU :      219904
            //Elapsed Ticks : Multiple Threads , Multiple CPU : 316914


            Stopwatch stopwatch = new Stopwatch();
            stopwatch.Start();

            string[] allFilesNames = Directory.GetFiles("C:\\Windows\\Media\\");

            #region Simple For Each
            //Console.WriteLine(allFilesNames.Count());
            //foreach (string name in allFilesNames)
            //{
            //    Console.WriteLine(name);
            //}
            #endregion

            #region Parallel For Each

            Parallel.ForEach(allFilesNames, (name) =>
            {
                Console.WriteLine(name);
            });
            #endregion

            stopwatch.Stop();
            Console.WriteLine("Time taken = {0}", stopwatch.ElapsedTicks);
            Console.ReadLine();

            #endregion

            #region Parallel LINQ / PLINQ

            #endregion

            #endregion
        }
    }
}
