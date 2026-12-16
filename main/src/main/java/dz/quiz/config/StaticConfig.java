package dz.quiz.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

@Configuration
public class StaticConfig implements WebMvcConfigurer {

    @Value("${brg-rend.frontend.no-store:false}")
    private boolean noStoreFrontendResources;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // When overriding default behavior, you need to add default(/) as well as added static paths(/webapp).

        // src/main/resources/static/...
        var staticResources = registry
                //.addResourceHandler("/**") // « /css/myStatic.css
                .addResourceHandler("/static/**") // « /static/css/myStatic.css
                .addResourceLocations(noStoreFrontendResources
                        ? new String[] {"file:./src/main/resources/static/", "classpath:/static/"}
                        : new String[] {"classpath:/static/"}); // Prefer live source files only in dev
        if (noStoreFrontendResources) {
            staticResources.setCacheControl(CacheControl.noStore());
        } else {
            staticResources.setCachePeriod(3600);
        }
        staticResources.resourceChain(true) // 4.1
//                .addResolver(new GzipResourceResolver()) // 4.1
                .addResolver(new PathResourceResolver()); //4.1

        // The clean /cod/... page aliases resolve relative asset URLs under /cod.
        // Serve those URLs from the same packaged static directories as the legacy pages.
        addCodStaticAlias(registry, "plugins");
        addCodStaticAlias(registry, "js");
        addCodStaticAlias(registry, "css");
        addCodStaticAlias(registry, "dist");
        addCodStaticAlias(registry, "fonts");
        addCodStaticAlias(registry, "img");
        addCodStaticAlias(registry, "images");

        // src/main/resources/templates/static/...
        registry
                .addResourceHandler("/templates/**") // « /templates/style.css
                .addResourceLocations("classpath:/templates/");

/*        // Do not use the src/main/webapp/... directory if your application is packaged as a jar.
        registry
                .addResourceHandler("/webapp/**") // « /webapp/css/style.css
                .addResourceLocations("/");

        // File located on disk
        registry
                .addResourceHandler("/system/files/**")
                .addResourceLocations("file:///D:/");*/

    }

    private void addCodStaticAlias(ResourceHandlerRegistry registry, String directory) {
        registry.addResourceHandler("/cod/" + directory + "/**")
                .addResourceLocations("classpath:/static/" + directory + "/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver());
    }
}
