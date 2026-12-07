using System.Diagnostics;

namespace TestThread
{
    internal class Program
    {
        static void Main(string[] args)
        {
            //Single Thread = 2991 MS
            //Multi Thread 10 = 604 MS
            //Parallel Programming = 541 MS

            Console.WriteLine("Main Thread ID is {0}", Thread.CurrentThread.ManagedThreadId);

            Stopwatch stopwatch = new Stopwatch();
            stopwatch.Start();
            #region To Test Single Thread

            //for (int i = 0; i < 10; i++)
            //{
            //    SuperComplexFunction();
            //}
            #endregion

            #region To Test Multiple Threads | On AVG On Single CPU
            //List<Thread> threads = new List<Thread>();

            //for (int i = 0; i < 10; i++)
            //{
            //    //SuperComplexFunction();
            //    Thread thread = new Thread(SuperComplexFunction);

            //    threads.Add(thread);

            //    thread.Start();
            //}

            //for (int i = 0; i < threads.Count; i++)
            //{
            //    threads[i].Join();
            //}
            #endregion

            #region Explicit Parallel Programming
            #region To Test Tasks running on Multiple Threads | On  Multiple CPUs

            //List<Task> tasks = new List<Task>();

            //for (int i = 0; i < 100; i++)
            //{
            //    Task task = new Task(SuperComplexFunction);
            //    tasks.Add(task);
            //    task.Start();
            //}


            //Task.WaitAll(tasks.ToArray());

            #endregion
            #endregion


            stopwatch.Stop();

            Console.WriteLine("Time taken = {0}", stopwatch.ElapsedMilliseconds);

            Console.ReadLine();
        }

        static void SuperComplexFunction()
        {

            Console.WriteLine("SuperComplexFunction is executed by Thread ID is {0}", Thread.CurrentThread.ManagedThreadId);

            for (int i = 0; i < 10000; i++)
            {
                for (int j = 0; j < 10000; j++)
                {
                    //Do nothing 
                }
            }
        }

    }
}
