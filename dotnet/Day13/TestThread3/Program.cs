using System.Diagnostics;

namespace TestThread3
{
    internal class Program
    {
        static void Main(string[] args)
        {
            #region Parallel LINQ
            //Normal LINQ : 10 MS
            //Parallel LINQ: 35 MS

            int[] numbers = Enumerable.Range(1, 1000000).ToArray();

            Stopwatch stopwatch = new Stopwatch();
            stopwatch.Start();

            var count = numbers.AsParallel().Where(n => n % 2 == 0)
                                       .Select(n => n).Count();

            stopwatch.Stop();

            Console.WriteLine(count);
            Console.WriteLine("time taken = {0}", stopwatch.ElapsedMilliseconds);

            Console.ReadLine();

            #endregion
        }
    }
}
