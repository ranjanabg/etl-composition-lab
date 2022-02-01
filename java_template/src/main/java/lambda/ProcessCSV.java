package lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import saaf.Inspector;
import saaf.Response;
import java.util.HashMap;
import java.io.Writer;
import java.util.*;
import java.io.*;  
import java.nio.charset.StandardCharsets;
import  com.amazonaws.services.s3.model.ObjectMetadata ;
import  com.amazonaws.services.s3.AmazonS3ClientBuilder; 
import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.GetObjectRequest;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.text.DateFormat;  


/**
 * @author Wes Lloyd
 * @author IRobert Cordingly
 * Pragati Patil
 */
public class ProcessCSV implements RequestHandler<Request, HashMap<String, Object>> {

    /**
     * Lambda Function Handler
     * 
     * @param request Request POJO with defined variables from Request.java
     * @param context 
     * @return HashMap that Lambda will automatically convert into JSON.
     */
    public HashMap<String, Object> handleRequest(Request request, Context context) {
        
        //Collect inital data.
        Inspector inspector = new Inspector();
        inspector.inspectAll();
 
// Create new file on S3
AmazonS3 s3Client1 = AmazonS3ClientBuilder.standard().build();

String srcBucket = request.getBucketname();
String srcKey = request.getFilename();
String srcKey1 = request.getFilename1();
String newColumn1 = request.getHeader1();
String newColumn2 = request.getHeader2();


S3Object s3Object = s3Client1.getObject(new GetObjectRequest(srcBucket, srcKey));
//get content of the file
InputStream objectData = s3Object.getObjectContent();
//scanning data line by line
String text = "";
String line = "";
Scanner scanner = new Scanner(objectData);
int i = 0;
int index = 0;
LambdaLogger logger = context.getLogger();
//Request[] req = new Request[10];
 List<Request> req = new ArrayList<Request>();
Map<String, Integer> map = new HashMap<>();
String[] header = new String[14];
int count = 1;
StringWriter sw = new StringWriter();     

while (scanner.hasNext()) {
       
line = scanner.nextLine();

String[] resArray = new String[16];


if(i == 0)
{
   header = line.split(",");
        for(int x = 0; x < header.length; x++)
        {
            sw.append(header[x]);
            sw.append(",");
        }
        sw.append(newColumn1 + ",");
        sw.append(newColumn2 + "\n");
}

try{
    String[] arr = line.split(",");

Request tmp = new Request();

tmp.setOrderPriority(arr[4]);
tmp.setOrderDate(arr[5]);
tmp.setShipDate(arr[7]);

tmp.setTotalRevenue(arr[11]);
tmp.setTotalProfit(arr[13]);
tmp.setOrderProcessingTime();

tmp.setGrossMargin();

resArray[0] = arr[0];

resArray[1] = arr[1];
resArray[2] = arr[2];
resArray[3] = arr[3];
resArray[4] = tmp.getOrderPriority();
DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy"); 
String strDate = dateFormat.format(tmp.getOrderDate());
String endDate = dateFormat.format(tmp.getShipDate());
resArray[5] = strDate;
resArray[6] = arr[6];
resArray[7] = endDate;
resArray[8] = arr[8];
resArray[9] = arr[9];
resArray[10] = arr[10];
resArray[11] = arr[11];
resArray[12] = arr[12];
resArray[13] = arr[13];
resArray[14] = Long.toString(tmp.getOrderProcessingTime());
resArray[15] = Float.toString(tmp.getGrossMargin()) ;


String strJoin = String.join(",",resArray) + "\n";
sw.append(strJoin);

}
catch(Exception e)
{
    logger.log( "in catch block" + e);
}

i++;
}
scanner.close();


byte[] bytes = sw.toString().getBytes(StandardCharsets.UTF_8);
InputStream is = new ByteArrayInputStream(bytes);
ObjectMetadata meta = new ObjectMetadata();
meta.setContentLength(bytes.length);
meta.setContentType("text/plain");

// Create new file on S3
AmazonS3 s3Client = AmazonS3ClientBuilder.standard().build();
s3Client.putObject(srcBucket, srcKey1, is, meta);

        
Response r = new Response();
r.setValue("Bucket: " + srcBucket + " filename:" + srcKey + " processed.");

        
        //****************START FUNCTION IMPLEMENTATION*************************
        //Add custom key/value attribute to SAAF's output. (OPTIONAL)
        //Create and populate a separate response object for function output. (OPTIONAL)
 
        inspector.consumeResponse(r);
        //****************END FUNCTION IMPLEMENTATION***************************
        
        //Collect final information such as total runtime and cpu deltas.
        inspector.inspectAllDeltas();
        return inspector.finish();
    }
}