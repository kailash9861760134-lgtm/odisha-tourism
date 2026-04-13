package com.example.odishatourism;

import com.example.odishatourism.model.*;
import com.example.odishatourism.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initDatabase(DistrictRepository districtRepo, PackageTourRepository tourRepo, UserRepository userRepo) {
        return args -> {
            if(userRepo.count() == 0) {
                User u = new User();
                u.setUsername("admin");
                u.setPassword("admin");
                u.setEmail("admin@odisha.gov");
                userRepo.save(u);
            }

            if(districtRepo.count() == 0) {
                String[][] districts = {
                    {"Puri", "Home of Lord Jagannath and the Golden Beach.", "/images/puri_beach.png", "19.8135", "85.8312", "Puri is a coastal city and a municipality in the state of Odisha in eastern India. It is one of the Char Dham pilgrimage sites for Hindus and is famous for the towering Jagannath Temple built in the 12th century."},
                    {"Khordha", "Capital city Bhubaneswar, City of Temples.", "/images/khordha_lingaraj.png", "20.2961", "85.8245", "Khordha district is famous for Bhubaneswar, known as the Temple City of India, featuring hundreds of ancient sandstone temples including the majestic Lingaraja."},
                    {"Cuttack", "The Silver City, known for Durga Puja and Bali Jatra.", "/images/cuttack_fort.png", "20.4625", "85.8828", "Cuttack is the former capital and the commercial hub of Odisha. It is widely known as the Silver City due to its history of exquisite 1000-year-old silver filigree works."},
                    {"Jajpur", "Biraja Kshetra, rich in historical heritage.", "/images/jajpur_temple.png", "20.8402", "86.3359", "Jajpur was the historic capital of Odisha during the Somavamshi dynasty. It remains a major Hindu pilgrimage site and is known as the Biraja Kshetra."},
                    {"Ganjam", "Gopalpur sea beach and Tara Tarini Temple.", "/images/ganjam_gopalpur.png", "19.3800", "84.9772", "Ganjam district spans across the eastern coastline. It boasts the serene Gopalpur-on-sea and acts as a gateway to the biodiversity hotspot of southern Chilika Lake."},
                    {"Mayurbhanj", "Similipal National Park and rich wildlife.", "/images/similipal_safari.png", "21.9320", "86.5332", "Mayurbhanj is known for its incredible natural beauty. It is home to the massive Similipal National Park, majestic royal Bengal tigers, and stunning waterfalls."},
                    {"Balasore", "Chandipur beach with receding waters.", "/images/balasore_chandipur.jpg", "21.4934", "86.9336", "Balasore is an industrial and cultural coastal hub. It is famous world-wide for Chandipur beach, where the sea playfully recedes up to 5 kilometers during the ebb tide!"},
                    {"Angul", "Industrial heartland of Odisha.", "https://loremflickr.com/800/600/india,nature,landscape?lock=1", "20.8436", "85.1500", "Angul is known for its coal mines, power plants, and the tranquil Satkosia Tiger Reserve on the Mahanadi River."},
                    {"Balangir", "Rich cultural heritage and folk arts.", "https://loremflickr.com/800/600/india,nature,landscape?lock=2", "20.7172", "83.4862", "Balangir is celebrated for its deep-rooted cultural heritage, Kosali dances, and the scenic Gandhamardan hills."},
                    {"Bargarh", "Famous for Dhanu Jatra.", "https://loremflickr.com/800/600/india,nature,landscape?lock=3", "21.3340", "83.6111", "Bargarh comes alive during Dhanu Jatra, the world's largest open-air theater festival celebrating the stories of Lord Krishna."},
                    {"Bhadrak", "Known for the Bhadrakali Temple.", "https://loremflickr.com/800/600/india,nature,landscape?lock=4", "21.0560", "86.5055", "Bhadrak is steeped in religious significance with historical shrines like the revered Bhadrakali and Akhandalamani Temple."},
                    {"Boudh", "Historic Buddhist monuments.", "https://loremflickr.com/800/600/india,nature,landscape?lock=5", "20.8354", "84.3211", "Boudh is marked by the presence of colossal ancient Buddha statues and early medieval temples along the Mahanadi river."},
                    {"Deogarh", "Pradhanpat waterfalls.", "https://loremflickr.com/800/600/india,nature,landscape?lock=6", "21.5367", "84.7333", "A primarily forested district, Deogarh is adorned with natural springs and the majestic Pradhanpat waterfall."},
                    {"Dhenkanal", "Kapilash Temple and exotic wildlife.", "https://loremflickr.com/800/600/india,nature,landscape?lock=7", "20.6654", "85.5947", "Dhenkanal houses the legendary Kapilash Temple, an important Shiva shrine, and the sprawling Saptasajya hill ranges."},
                    {"Gajapati", "Mahendragiri peak and tribal culture.", "https://loremflickr.com/800/600/india,nature,landscape?lock=8", "18.8055", "84.0041", "Gajapati district features the lofty Mahendragiri peaks, mentioned in ancient epics like the Ramayana and Mahabharata."},
                    {"Jagatsinghpur", "Paradip Port and agricultural hub.", "https://loremflickr.com/800/600/india,nature,landscape?lock=9", "20.2662", "86.1663", "A prosperous coastal district, Jagatsinghpur is primarily famous for the Paradip port and the Sarala Temple."},
                    {"Jharsuguda", "Emerging industrial hub.", "https://loremflickr.com/800/600/india,nature,landscape?lock=10", "21.8542", "84.0076", "An industrialized zone that is seeing rapid growth, home to many metallic and thermal power setups."},
                    {"Kalahandi", "Ancient civilizations and waterfalls.", "https://loremflickr.com/800/600/india,nature,landscape?lock=11", "19.9079", "83.1539", "Kalahandi is rich in archaeology, famously harboring the beautiful Phurlijharan waterfall and ancient civilization mounds in Asurgarh."},
                    {"Kandhamal", "Lush green forests and waterfalls.", "https://loremflickr.com/800/600/india,nature,landscape?lock=12", "20.2013", "84.0006", "Known for the mesmerizing Kashmir of Odisha—Daringbadi—and extensive turmeric farmlands cascading over the hills."},
                    {"Kendrapara", "Bhitarkanika Mangroves.", "https://loremflickr.com/800/600/india,nature,landscape?lock=13", "20.4984", "86.4253", "Famous for the Bhitarkanika National Park, harboring saltwater crocodiles and pristine mangrove ecosystems."},
                    {"Kendujhar", "Waterfalls and mineral-rich hills.", "https://loremflickr.com/800/600/india,nature,landscape?lock=14", "21.6288", "85.8051", "A district that boasts incredible cascades like Sanaghagara and Badaghagara, along with extensive iron-ore mining."},
                    {"Koraput", "Tribal heartland and rolling hills.", "https://loremflickr.com/800/600/india,nature,landscape?lock=15", "18.8135", "82.7144", "Koraput is famous for its vibrant tribal culture, the Deomali peak, and lush green mountainous terrains."},
                    {"Malkangiri", "Remote natural beauty.", "https://loremflickr.com/800/600/india,nature,landscape?lock=16", "18.3491", "81.8906", "A deep southern district separated by hills and rivers from the rest, retaining raw tribal beauty and dense woods."},
                    {"Nabarangpur", "Agriculture and folklore.", "https://loremflickr.com/800/600/india,nature,landscape?lock=17", "19.2274", "82.5484", "Lush green forests and maize farms make up the agrarian backdrop of Nabarangpur."},
                    {"Nayagarh", "Kanteimundi Brinjal and sweet cheese.", "https://loremflickr.com/800/600/india,nature,landscape?lock=18", "20.1293", "85.1054", "World famous for the sweet Chhena Poda dessert and picturesque Baisipalli forest reserves."},
                    {"Nuapada", "Sunabeda Wildlife Sanctuary.", "https://loremflickr.com/800/600/india,nature,landscape?lock=19", "20.8354", "82.5292", "Host to the Sunabeda sanctuary protecting diverse flora and fauna along interstate borders."},
                    {"Rayagada", "Tribal craftsmanship and landscapes.", "/images/960px-Rayagada_Railway_Station.jpg", "19.1670", "83.8183", "Characterized by beautiful waterfalls like Majhighariani and vibrant Dongria Kondh tribal settlements."},
                    {"Sambalpur", "Hirakud Dam and Sambalpuri sarees.", "https://loremflickr.com/800/600/india,nature,landscape?lock=20", "21.4669", "83.9812", "Famous globally for Sambalpuri handloom sarees and the majestic Hirakud Dam across the Mahanadi."},
                    {"Subarnapur", "Sonepur, the temple town.", "https://loremflickr.com/800/600/india,nature,landscape?lock=21", "20.8415", "83.9248", "Often referred to as the second Varanasi, renowned for its cluster of ancient temples along river confluences."},
                    {"Sundargarh", "Steel city Rourkela.", "/images/960px-RSP_Administrative_Building.png", "22.1158", "84.0326", "A rapidly modernizing district known predominantly for the Rourkela Steel Plant and robust tribal arts."}
                };
                for (String[] dData : districts) {
                    District d = new District();
                    d.setName(dData[0]);
                    d.setDescription(dData[1]);
                    d.setImageUrl(dData[2]);
                    d.setLat(Double.parseDouble(dData[3]));
                    d.setLng(Double.parseDouble(dData[4]));
                    d.setFullDescription(dData[5]);
                    districtRepo.save(d);
                }
            }

            if(tourRepo.count() == 0) {
                PackageTour p1 = new PackageTour();
                p1.setTitle("Golden Triangle Tour");
                p1.setDuration("3 Days / 2 Nights");
                p1.setPrice("₹ 4,500");
                p1.setImageUrl("/images/konark_temple.png");
                p1.setFullDescription("Explore the majestic Golden Triangle of Odisha covering the spiritual city of Puri, the historic Konark Sun Temple, and the vibrant Temple City of Bhubaneswar.");

                PackageTour p2 = new PackageTour();
                p2.setTitle("Similipal Wildlife Safari");
                p2.setDuration("4 Days / 3 Nights");
                p2.setPrice("₹ 6,200");
                p2.setImageUrl("/images/similipal_safari.png");
                p2.setFullDescription("Embark on a thrilling wildlife safari in Similipal National Park, known for its pristine cascading waterfalls, dense forests, and magnificent royal Bengal tigers.");

                PackageTour p3 = new PackageTour();
                p3.setTitle("Chilika Lake Retreat");
                p3.setDuration("3 Days / 2 Nights");
                p3.setPrice("₹ 5,000");
                p3.setImageUrl("/images/ganjam_gopalpur.png");
                p3.setFullDescription("Enjoy a peaceful retreat at Chilika Lake, relaxing by the largest coastal lagoon in India and spotting beautiful Irrawaddy dolphins and migratory birds.");

                PackageTour p4 = new PackageTour();
                p4.setTitle("Tribal Koraput Exploration");
                p4.setDuration("5 Days / 4 Nights");
                p4.setPrice("₹ 8,500");
                p4.setImageUrl("https://loremflickr.com/800/600/india,nature,landscape?lock=22");
                p4.setFullDescription("Dive deep into the rich indigenous culture of Koraput, exploring vibrant tribal markets, beautiful valleys, and ancient traditional lifestyles.");

                PackageTour p5 = new PackageTour();
                p5.setTitle("Bhitarkanika Mangrove Safari");
                p5.setDuration("2 Days / 1 Night");
                p5.setPrice("₹ 3,200");
                p5.setImageUrl("https://loremflickr.com/800/600/india,nature,landscape?lock=23");
                p5.setFullDescription("Cruise through the dense mangrove forests of Bhitarkanika, a thrilling estuarine ecosystem home to giant saltwater crocodiles and exotic kingfishers.");

                PackageTour p6 = new PackageTour();
                p6.setTitle("Buddhist Heritage Tour");
                p6.setDuration("4 Days / 3 Nights");
                p6.setPrice("₹ 5,800");
                p6.setImageUrl("https://loremflickr.com/800/600/india,nature,landscape?lock=24");
                p6.setFullDescription("Uncover the ancient Buddhist relics of Odisha, travelling through the peaceful ruins, viharas, and stupas of the Diamond Triangle (Ratnagiri, Udayagiri, Lalitagiri).");

                tourRepo.save(p1);
                tourRepo.save(p2);
                tourRepo.save(p3);
                tourRepo.save(p4);
                tourRepo.save(p5);
                tourRepo.save(p6);
            }
        };
    }
}
