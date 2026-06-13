import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Scanner;

public class monitor {

    static ArrayList<String> urls = new ArrayList<>();
    static ArrayList<String> urlProtocol = new ArrayList<>();
    static ArrayList<String> urlHost = new ArrayList<>();
    static ArrayList<String> urlPath = new ArrayList<>();
    public static void main(String[] args) throws IOException {
// get urls file from command line
        String urlsFile = null;

        Scanner sc = new Scanner(System.in);

        if (args.length == 0) {
            System.out.println();
            System.out.println("Usage: java monitor urls_file");
            System.exit(0);
        }

        String filename = args[0];

        File  file = new File(filename);



        Scanner fileReader = new Scanner(new FileInputStream(file));
        while (fileReader.hasNext()) {
            urlsFile = fileReader.next();

            urls.add(urlsFile);

            String[] urlsArray = urlsFile.split(":");

            urlProtocol.add(urlsArray[0]);

            String address =urlsFile.split("/")[2];



            urlHost.add(address);
        }

        /*

        for (int i = 0; i < urls.size(); i++) {
            System.out.println(urls.get(i));
            System.out.println(urlProtocol.get(i));
            System.out.println(urlHost.get(i));
        }

*/



// create HTTP client instance for http://inet.cs.fiu.edu/

        for(int i = 0; i < urls.size(); i++) {

            if(urlProtocol.get(i).equals("https")){
               return;
            }
            else{
                try{
                    HTTPClient client = new HTTPClient(urlHost.get(i), 80);

                    String path = client.getPath(urls.get(i));
                    System.out.println("URL: "+urls.get(i));
                    if(!(path.isEmpty()))
                    {
                        //System.out.println(path);
                        client.request(path);
                        client.response();
                        client.disconnect();

                    }
                    else{
                        client.request("/");
                        client.response();
                        client.disconnect();
                    }



                }
                catch(Exception e){
                    String networkError ="URL: "+ urls.get(i)+"\n"+
                            "Status: Network Error";
                    System.out.println(networkError);

                }
            }
            System.out.println();

        }



    }
}
class HTTPClient {
    private String host = null; // server host
    private Socket socket = null; // TCP socket
    private BufferedReader reader = null; // reader
    private BufferedWriter writer = null; // writer

    public HTTPClient(String host, int port) throws IOException {
        this.host = host;
        socket = new Socket(host, port);
        reader = new BufferedReader(new
                InputStreamReader(socket.getInputStream()));
        writer = new BufferedWriter(new
                OutputStreamWriter(socket.getOutputStream()));
    }

    public void request(String path) throws IOException {
        String message = "";
        message += "GET " + path + " HTTP/1.0\r\n";
        message += "Host: " + host + "\r\n";
        message += "Connection: close"+"\r\n";
        message += "User-Agent: JavaMonitor"+"\r\n";
        message += "Accept-Language: en-US"+"\r\n";
        message += "\r\n";
        writer.write(message);
        writer.flush();
    }

    public void response() throws IOException {
        String line = null;


        Boolean redirect = false;
        String location = "";
        while ((line = reader.readLine()) != null) {



            if(line.contains("HTTP/1.0")){

                String status= line.split("HTTP/1.0 ")[1];
                System.out.println("Status: "+status);

                if(status.contains("30")){
                    redirect = true;
                }
            }
            else if(line.contains("HTTP/1.1")){
                String status= line.split("HTTP/1.1 ")[1];
                System.out.println("Status: "+status);
                if(status.contains("30")){
                    redirect = true;
                }

            }

            if(line.contains("Location: ")){
                String address = line.split("Location: ")[1];

                System.out.println("Redirected URL: "+address);
                location = address.split("/")[2];



                String path = getPath(address);
                if(path.isEmpty()){
                    Redirection(location, redirect, "/");
                }
                else{
                    Redirection(location, redirect, path);
                }

            }
            if(line.contains("img src=")){

                String image = line.split("\"")[1];


                if(image.contains("http")){
                    System.out.println("Referenced URL: "+image);
                    String noProtocol = image.split("/")[2];

                    String path = getPath(image);

                    Redirection(noProtocol,true, path);
                }
                else{
                    System.out.println("Referenced URL: "+"http://"+this.host+image);

                    Redirection(this.host, true, image);
                }

            }

        }


    }
    private void Redirection(String location, Boolean b , String path) throws IOException {
        if(b) {
            try {

                HTTPClient client = new HTTPClient(location, 80);
                client.request(path);
                client.response();
                client.disconnect();

            } catch (Exception e) {
                String networkError = "URL: " + location + "\n" +
                        "Status: Network Error";
                System.out.println(networkError);

            }
        }

    }
    public String getPath(String url){
        int index = url.indexOf("/",7);

        String path;

        path =url.substring(index,url.length());

        return path;

    }

    public void disconnect() throws IOException {
        socket.close();
    }
}