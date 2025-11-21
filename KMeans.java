import java.io.*;
import java.util.*;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.*;
import org.apache.hadoop.io.*;
import org.apache.hadoop.mapreduce.*;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

public class KMeans {

    // --------------------- Helper functions ---------------------
    public static double distance(double[] p1, double[] p2) {
        double sum = 0;
        for (int i = 0; i < p1.length; i++) {
            double diff = p1[i] - p2[i];
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }

    public static double[] parsePoint(String line) {
        String[] parts = line.trim().split(",");
        double[] p = new double[parts.length];
        for (int i = 0; i < parts.length; i++)
            p[i] = Double.parseDouble(parts[i]);
        return p;
    }

    public static String pointToString(double[] p) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < p.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(p[i]);
        }
        return sb.toString();
    }

    // --------------------- Mapper ---------------------
    public static class KMeansMapper extends Mapper<LongWritable, Text, IntWritable, Text> {
        List<double[]> centroids = new ArrayList<>();

        protected void setup(Context context) throws IOException {
            Configuration conf = context.getConfiguration();
            Path centroidsPath = new Path(conf.get("centroidsPath"));
            FileSystem fs = FileSystem.get(conf);
            BufferedReader br = new BufferedReader(new InputStreamReader(fs.open(centroidsPath)));
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty())
                    centroids.add(parsePoint(line));
            }
            br.close();
        }

        public void map(LongWritable key, Text value, Context context)
                throws IOException, InterruptedException {
            double[] point = parsePoint(value.toString());
            int nearest = 0;
            double minDist = Double.MAX_VALUE;
            for (int i = 0; i < centroids.size(); i++) {
                double dist = distance(point, centroids.get(i));
                if (dist < minDist) {
                    minDist = dist;
                    nearest = i;
                }
            }
            context.write(new IntWritable(nearest), new Text(value.toString()));
        }
    }

    // --------------------- Reducer ---------------------
    public static class KMeansReducer extends Reducer<IntWritable, Text, IntWritable, Text> {
        public void reduce(IntWritable key, Iterable<Text> values, Context context)
                throws IOException, InterruptedException {
            List<double[]> points = new ArrayList<>();
            for (Text v : values)
                points.add(parsePoint(v.toString()));

            int dim = points.get(0).length;
            double[] newCentroid = new double[dim];
            for (double[] p : points)
                for (int i = 0; i < dim; i++)
                    newCentroid[i] += p[i];

            for (int i = 0; i < dim; i++)
                newCentroid[i] /= points.size();

            context.write(key, new Text(pointToString(newCentroid)));
        }
    }

    // --------------------- Driver ---------------------
    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("Usage: KMeans <input> <centroids> <output>");
            System.exit(2);
        }

        Configuration conf = new Configuration();
        conf.set("centroidsPath", args[1]);

        Job job = Job.getInstance(conf, "KMeans");
        job.setJarByClass(KMeans.class);
        job.setMapperClass(KMeansMapper.class);
        job.setReducerClass(KMeansReducer.class);
        job.setOutputKeyClass(IntWritable.class);
        job.setOutputValueClass(Text.class);
        FileInputFormat.addInputPath(job, new Path(args[0]));
        FileOutputFormat.setOutputPath(job, new Path(args[2]));

        job.waitForCompletion(true);
    }
}
