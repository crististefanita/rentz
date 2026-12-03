package atf.rentz.libraries;

import atf.governance.LibraryIdentity;
import atf.governance.publication.PublishedLibrary;
import atf.governance.xml.XmlDocuments;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.JarFile;
import org.w3c.dom.Element;

/** Consumer-owned acceptance of physical pairs; never builds a common implementation. */
final class LibraryAdoption {
    static final ObjectMapper JSON=new ObjectMapper(com.fasterxml.jackson.core.JsonFactory.builder().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build()).enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    static final List<String> NAMES=List.of("core","reporting","console","mock","test-kit","governance-kit");
    record Pair(String name,String coordinate,Path jar,Path pom,String jarHash,String pomHash,String marker){}
    static void require(boolean condition,String code){if(!condition)throw new IllegalStateException(code);}
    static String hash(Path file)throws Exception{return PublishedLibrary.sha256(file);}
    static Element xml(byte[] bytes)throws Exception{
        return XmlDocuments.parse(new String(bytes, java.nio.charset.StandardCharsets.UTF_8), XmlDocuments.DtdPolicy.REJECT).getDocumentElement();
    }
    static String child(Element element,String name){
        var values=XmlDocuments.children(element,name);require(values.size()==1,"LIB-POM-FIELD:"+name);
        return values.getFirst().getTextContent().strip();
    }
    private static void verifyPair(Path root, String coordinate, Path jar, Path pom, String jarHash, String pomHash) throws Exception {
        try {
            PublishedLibrary.verifyPair(root, new PublishedLibrary.Pair(coordinate,
                    root.relativize(jar).toString().replace('\\','/'), root.relativize(pom).toString().replace('\\','/'), jarHash.toLowerCase(java.util.Locale.ROOT), pomHash.toLowerCase(java.util.Locale.ROOT)));
        } catch (PublishedLibrary.PublicationException invalid) {
            String code=switch(invalid.code()) {
                case HASH_JAR -> "LIB-JAR-HASH";
                case HASH_POM -> "LIB-POM-HASH";
                case COORDINATE -> "LIB-POM-COORDINATE";
                case EMBEDDED_POM -> "LIB-EMBEDDED-POM";
                case SOURCE_INPUTS -> "LIB-INPUTS-DIGEST";
                case QUALIFICATION -> "LIB-NATIVE-CATALOG";
                case LOADED_IDENTITY -> "LIB-CODE-SOURCE";
                case SCOPE -> "LIB-PAIR";
                case LAYOUT -> "LIB-EMBEDDED-SOURCE";
            };
            throw new IllegalStateException(code,invalid);
        }
    }
    private static void verifyProducer(Path root,JsonNode kit) throws Exception {
        require(kit.path("producerModule").asText().equals("atf-governance-kit")
                && kit.path("producerCommit").asText().matches("[0-9a-f]{40}"),"LIB-PRODUCER-SNAPSHOT");
        var inputs=new ArrayList<PublishedLibrary.SourceInput>();
        for(var input:kit.required("producerInputFiles")) inputs.add(new PublishedLibrary.SourceInput(input.required("path").asText(),input.required("sha256").asText()));
        var proof=kit.required("nativeQualification");
        for(String field:List.of("tests","failures","errors","skipped"))
            require(proof.required(field).isIntegralNumber()&&proof.required(field).canConvertToInt(),"LIB-NATIVE-CATALOG");
        require(kit.required("sourceIncluded").isBoolean(),"LIB-EMBEDDED-SOURCE");
        var descriptor=new PublishedLibrary.Descriptor(kit.required("coordinate").asText(),
                kit.required("jar").asText(),kit.required("pom").asText(),kit.required("jarSha256").asText(),kit.required("pomSha256").asText(),
                kit.required("sourceIncluded").booleanValue(),kit.required("producerSourceInputsSha256").asText(),inputs,
                new PublishedLibrary.Qualification(proof.required("tests").intValue(),proof.required("failures").intValue(),
                        proof.required("errors").intValue(),proof.required("skipped").intValue()));
        try { PublishedLibrary.verify(root,descriptor); }
        catch(PublishedLibrary.PublicationException invalid){
            String code=switch(invalid.code()){
                case SOURCE_INPUTS -> "LIB-INPUTS-DIGEST";
                case QUALIFICATION -> "LIB-NATIVE-CATALOG";
                case LAYOUT -> "LIB-EMBEDDED-SOURCE";
                default -> "LIB-PROVENANCE";
            };
            throw new IllegalStateException(code,invalid);
        }
    }
    static void fields(JsonNode node,String... expected){var names=new HashSet<String>();node.fieldNames().forEachRemaining(names::add);require(names.equals(Set.of(expected)),"LIB-POLICY-FIELDS");}
    static List<Pair> inspect(Path root)throws Exception{
        var policy=JSON.readTree(root.resolve("config/library-adoption.json").toFile());
        fields(policy,"schemaVersion","consumer","sourceOwner","artifacts","guides");
        require(policy.required("schemaVersion").isIntegralNumber()&&policy.required("schemaVersion").intValue()==1&&policy.required("consumer").asText().equals("atf_j5")&&policy.required("sourceOwner").asText().equals("atf_j0"),"LIB-OWNERSHIP");
        var provenance=JSON.readTree(root.resolve("config/library-provenance.json").toFile());
        require(provenance.required("consumer").asText().equals(policy.required("consumer").asText()),"LIB-CONSUMER");
        var adoption=provenance.required("consumerAdoption");require(adoption.required("consumer").asText().equals("atf_j5")&&adoption.required("upstreamQualificationInherited").isBoolean()&&!adoption.required("upstreamQualificationInherited").booleanValue(),"LIB-CONSUMER-QUALIFICATION");
        var properties=XmlDocuments.child(XmlDocuments.parse(root.resolve("pom.xml"),XmlDocuments.DtdPolicy.REJECT).getDocumentElement(),"properties");
        require(policy.required("artifacts").isArray()&&policy.required("artifacts").size()==NAMES.size(),"LIB-ARTIFACTS");
        var pairs=new ArrayList<Pair>();var ids=new HashSet<String>();var expectedFiles=new HashSet<String>();
        for(var artifact:policy.required("artifacts")){
            fields(artifact,"name","marker");String name=artifact.required("name").asText(),marker=artifact.required("marker").asText();
            require(NAMES.contains(name)&&ids.add(name),"LIB-ARTIFACT");
            String namespace = switch (name) {
                case "test-kit" -> "atf.testkit.";
                case "governance-kit" -> "atf.governance.";
                default -> "atf." + name + ".";
            };
            require(marker.startsWith(namespace),"LIB-ARTIFACT");
            String version=child(properties,"atf."+(name.equals("test-kit")?"testkit":name)+".version");require(version.matches("[a-zA-Z0-9_.-]+")&&!version.contains(".."),"LIB-VERSION");
            String coordinate="atf.api:atf-"+name+":"+version;Path jar=root.resolve("lib/atf-"+name+"-"+version+".jar"),pom=root.resolve("lib/atf-"+name+"-"+version+".pom");
            expectedFiles.add(jar.getFileName().toString());expectedFiles.add(pom.getFileName().toString());
            require(!Files.exists(root.resolve("atf-"+name)),"LIB-SOURCE-SHADOW");require(Files.isRegularFile(jar)&&Files.isRegularFile(pom),"LIB-PAIR");
            JsonNode metadata=null;String jarHash,pomHash;
            if(name.equals("governance-kit") || name.equals("core")){
                var kit = provenance.required("governanceLibrary");
                metadata = name.equals("core") ? kit.required("dependencies").get(0) : kit;
                require(metadata.required("coordinate").asText().equals(coordinate), "LIB-COORDINATE");
                require(metadata.required("jar").asText().equals("lib/" + jar.getFileName())
                        && metadata.required("pom").asText().equals("lib/" + pom.getFileName()),"LIB-PROVENANCE-PATH");
                jarHash = metadata.required("jarSha256").asText();
                pomHash = metadata.required("pomSha256").asText();
                require(kit.required("producerInputFiles").isArray() && !kit.required("producerInputFiles").isEmpty()
                        && kit.required("producerSourceInputsSha256").asText().matches("(?i)[0-9a-f]{64}"),"LIB-INPUTS");
                boolean producerTests = false;
                for (var input : kit.required("producerInputFiles")) {
                    if (input.required("path").asText().startsWith("src/test/java/")) producerTests = true;
                    require(input.required("sha256").asText().matches("(?i)[0-9a-f]{64}"),"LIB-INPUTS");
                }
                require(producerTests, "LIB-NATIVE-CATALOG");
            }else if(name.equals("reporting")){
                for(var entry:provenance.required("libraries"))if(entry.required("artifact").asText().equals(coordinate)){require(metadata==null,"LIB-DUPLICATE-PROVENANCE");metadata=entry;}
                require(metadata!=null&&metadata.required("upstreamProducer").asText().equals("atf_j0"),"LIB-PROVENANCE");
                jarHash=metadata.required("files").required("jar").required("sha256").asText();pomHash=metadata.required("files").required("pom").required("sha256").asText();
                require(metadata.required("files").required("jar").required("path").asText().equals("lib/"+jar.getFileName())&&metadata.required("files").required("pom").required("path").asText().equals("lib/"+pom.getFileName()),"LIB-PROVENANCE-PATH");
            }else{
                metadata=provenance.required("platformLibraries").required(name);require(metadata.required("coordinate").asText().equals(coordinate),"LIB-COORDINATE");
                var ownership=provenance.required("platformLibraryOwnership");require(ownership.required("sourceOwner").asText().equals("atf_j0")&&ownership.required("feedbackOwner").asText().equals("atf_j0"),"LIB-OWNERSHIP");
                jarHash=metadata.required("binarySha256").asText();pomHash=metadata.required("publishedPomSha256").asText();
            }
            verifyPair(root,coordinate,jar,pom,jarHash,pomHash);
            if(name.equals("governance-kit")) verifyProducer(root,provenance.required("governanceLibrary"));
            if (!name.equals("core") && !name.equals("governance-kit")) {
            var inputs=metadata.required("producerInputs");require(inputs.required("files").isIntegralNumber()&&inputs.required("files").intValue()>0&&inputs.required("sha256").asText().matches("(?i)[0-9a-f]{64}"),"LIB-INPUTS");
            require(inputs.required("nativeTests").isArray()&&!inputs.required("nativeTests").isEmpty(),"LIB-NATIVE-CATALOG");
            var nativePaths=new HashSet<String>();for(var test:inputs.required("nativeTests")){
                String path=test.required("path").asText();require(path.startsWith("src/test/java/")&&!path.contains("..")&&!path.contains("\\")&&nativePaths.add(path)&&test.required("sha256").asText().matches("(?i)[0-9a-f]{64}"),"LIB-NATIVE-CATALOG");
            }
            if(metadata.has("producerInputsSha256"))require(PublishedLibrary.sha256(JSON.writeValueAsBytes(inputs)).equalsIgnoreCase(metadata.required("producerInputsSha256").asText()),"LIB-INPUTS-DIGEST");
            }
            try(var archive=new JarFile(jar.toFile())){
                require(archive.getJarEntry(marker.replace('.','/')+".class")!=null,"LIB-MARKER");
                for(var entry:archive.stream().toList()){
                    if(entry.getName().endsWith(".class"))require(entry.getName().startsWith(namespace.replace('.', '/')),"LIB-FOREIGN-CLASS");
                }
            }
            pairs.add(new Pair(name,coordinate,jar,pom,jarHash,pomHash,marker));
        }
        var guides=policy.required("guides");require(guides.isArray()&&guides.size()==7,"LIB-GUIDES");for(var guide:guides){String name=guide.asText();require(name.matches("README(?:\\.(?:Core|Reporting|Console|Mock|TestKit|Governance))?\\.md")&&expectedFiles.add(name),"LIB-GUIDES");}
        try(var entries=Files.list(root.resolve("lib"))){var actual=entries.toList();require(actual.stream().allMatch(Files::isRegularFile)&&actual.stream().map(p->p.getFileName().toString()).collect(java.util.stream.Collectors.toSet()).equals(expectedFiles),"LIB-FLAT-LAYOUT");}
        return List.copyOf(pairs);
    }
    static void loaded(Pair pair,Class<?> type)throws Exception{
        var identity=LibraryIdentity.loaded(type);
        require(identity.archive()&&identity.sha256().equalsIgnoreCase(pair.jarHash()),"LIB-CODE-SOURCE");
    }
}
