package cn.paperfly.workbench.update;

import cn.paperfly.workbench.BuildConfig;
import java.io.*;
import java.net.*;

/** App-UID network adapter for update checks only. It has no access to the privileged workspace service. */
public final class UpdateClient implements AutoCloseable {
    private static final String BASE=BuildConfig.UPDATE_ORIGIN;
    public static boolean usesGitHub(){return BASE.isEmpty();}
    private volatile boolean closed;
    private volatile HttpURLConnection active;
    public UpdateClient(){}
    private HttpURLConnection open(URI url,String accept)throws Exception{
        if(closed)throw new IOException("更新操作已取消");
        HttpURLConnection connection=(HttpURLConnection)url.toURL().openConnection();active=connection;
        connection.setConnectTimeout(8000);connection.setReadTimeout(15000);connection.setInstanceFollowRedirects(false);connection.setUseCaches(false);
        connection.setRequestProperty("Accept",accept);connection.setRequestProperty("User-Agent","OpenWorkbench/"+BuildConfig.VERSION_NAME);
        if(closed){connection.disconnect();throw new IOException("更新操作已取消");}return connection;
    }
    public UpdateRelease check()throws Exception{
        boolean github=usesGitHub();
        URI url=github?GitHubRelease.LATEST:URI.create(BASE+"/api/v1/apps/"+UpdateRelease.APP_ID+"/"+UpdateRelease.CHANNEL+"/latest?platform=android&arch=universal&currentVersionCode="+BuildConfig.VERSION_CODE);
        HttpURLConnection connection=open(url,github?"application/vnd.github+json":"application/json");
        try{
            if(github)connection.setRequestProperty("X-GitHub-Api-Version","2022-11-28");
            int status=connection.getResponseCode();
            if(!github&&status==204)return null;
            if(github&&(status==403||status==429))throw new IOException("GitHub 暂时限制了更新检查，请稍后重试。");
            if(status!=200)throw new IOException((github?"GitHub 发布服务":"更新中心")+"暂不可用（"+status+"）");
            try(InputStream in=connection.getInputStream();ByteArrayOutputStream bytes=new ByteArrayOutputStream()){
                byte[] buffer=new byte[4096];int count;long deadline=System.nanoTime()+20_000_000_000L;
                while((count=in.read(buffer))!=-1){if(closed||System.nanoTime()>deadline)throw new IOException("更新检查超时或已取消");if(bytes.size()+count>128*1024)throw new IOException("更新清单过大");bytes.write(buffer,0,count);}
                String body=bytes.toString("UTF-8");
                return github?GitHubRelease.parse(body,BuildConfig.VERSION_NAME)
                        :UpdateRelease.parse(body,URI.create(BASE),BuildConfig.VERSION_CODE);
            }
        }finally{disconnect(connection);}
    }
    private void disconnect(HttpURLConnection connection){
        connection.disconnect();
        if(active==connection)active=null;
    }
    @Override public void close(){closed=true;HttpURLConnection connection=active;if(connection!=null)connection.disconnect();}
}
