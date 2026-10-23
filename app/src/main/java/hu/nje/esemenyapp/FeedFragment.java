package hu.nje.esemenyapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FeedFragment extends Fragment {
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_feed, container, false);

        List<Event> events = new ArrayList<>();
        events.add(new Event("Közösségi grillezés", "2026-11-05", "Városi park", "Hozz valamit a közös asztalra.", false));
        events.add(new Event("Társasjáték est", "2026-11-08", "Közösségi ház", "Kezdőket is várunk.", true));
        events.add(new Event("Őszi kirándulás", "2026-11-10", "Normafa", "Kényelmes cipőt és vizet hozz magaddal.", false));
        events.add(new Event("Filmklub", "2026-11-12", "Kulturális központ", "A film után közösen beszélgetünk.", true));
        events.add(new Event("Közös bográcsozás", "2026-11-14", "Erdei pihenő", "Hozz egy hozzávalót a közös ételhez.", false));
        events.add(new Event("Könyvcsere délután", "2026-11-16", "Városi könyvtár", "Hozd el a már kiolvasott könyveidet.", false));
        events.add(new Event("Kézműves foglalkozás", "2026-11-18", "Közösségi ház", "Az alapanyagokat mi biztosítjuk.", false));
        events.add(new Event("Közös futás", "2026-11-20", "Városi stadion", "Minden tempóban futót szívesen látunk.", true));
        events.add(new Event("Fotós séta", "2026-11-22", "Belvárosi főtér", "Hozd magaddal a fényképezőgépedet vagy telefonodat.", false));
        events.add(new Event("Karaoke este", "2026-11-24", "Ifjúsági klub", "Válaszd ki előre a kedvenc dalodat.", false));
        events.add(new Event("Közös sütés", "2026-11-26", "Közösségi konyha", "Oszd meg velünk a kedvenc receptedet.", false));
        events.add(new Event("Helytörténeti séta", "2026-11-28", "Városháza előtt", "Ismerjük meg együtt városunk múltját.", false));
        events.add(new Event("Adománygyűjtő vásár", "2026-11-30", "Művelődési ház", "Hozz magaddal elajándékozható tárgyakat.", false));
        events.add(new Event("Közös kerékpártúra", "2026-12-02", "Városi park bejárata", "Ellenőrizd indulás előtt a kerékpárodat.", false));
        events.add(new Event("Karácsonyi kézműveskedés", "2026-12-04", "Közösségi ház", "Készítsünk együtt egyedi ünnepi díszeket.", true));
        events.add(new Event("Mikulásváró délután", "2026-12-06", "Gyermekközpont", "A gyerekeket játékos programok várják.", false));
        events.add(new Event("Téli társasjáték-bajnokság", "2026-12-08", "Ifjúsági klub", "Jelentkezz egyénileg vagy csapatban.", true));
        events.add(new Event("Adventi koncert", "2026-12-10", "Városi templom", "Élvezzük együtt az ünnepi dallamokat.", false));
        events.add(new Event("Forrócsoki-parti", "2026-12-12", "Közösségi kávézó", "Kóstolj meg többféle forró csokoládét.", false));
        events.add(new Event("Karácsonyi filmest", "2026-12-14", "Kulturális központ", "Hozz takarót és kedvenc rágcsálnivalót.", false));
        events.add(new Event("Mézeskalács-díszítés", "2026-12-16", "Közösségi konyha", "A mézeskalácsokat közösen dekoráljuk.", true));
        events.add(new Event("Ünnepi adománycsomagolás", "2026-12-18", "Városi könyvtár", "Segítsünk örömet szerezni a rászorulóknak.", false));
        events.add(new Event("Téli fotókiállítás", "2026-12-20", "Művelődési ház", "Hozd el saját téli fotóidat is.", false));
        events.add(new Event("Évzáró közösségi vacsora", "2026-12-28", "Közösségi ház", "Egy közös vacsorával búcsúztatjuk az évet.", false));
        events.add(new Event("Újévi célkitűző workshop", "2027-01-03", "Városi könyvtár", "Gondoljuk át együtt a következő év terveit.", false));

        RecyclerView recyclerView = view.findViewById(R.id.recyclerEvents);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(new EventAdapter(events));

        return view;
    }
}