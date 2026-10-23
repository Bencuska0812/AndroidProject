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
        events.add(new Event("Közösségi grillezés", "2026-11-05", "Városi park", "Hozz valamit a közös asztalra."));
        events.add(new Event("Társasjáték est", "2026-11-08", "Közösségi ház", "Kezdőket is várunk."));
        events.add(new Event("Futóklub", "2026-11-10", "Sportpálya", "Minden tempó jöhet."));
        events.add(new Event("Filmklub", "2026-11-14", "Városi könyvtár", "Beszélgetés a film után."));
        events.add(new Event("Közös kerékpártúra", "2026-11-16", "Fő tér", "Fedezzük fel együtt a környéket."));
        events.add(new Event("Kézműves délután", "2026-11-18", "Művelődési központ", "Hozd magaddal a kreativitásodat."));
        events.add(new Event("Közösségi piknik", "2026-11-20", "Tóparti rét", "Ételről és jókedvről gondoskodjunk együtt."));
        events.add(new Event("Kvízest", "2026-11-22", "Ifjúsági klub", "Tedd próbára a tudásodat!"));
        events.add(new Event("Közös társas futás", "2026-11-24", "Városi stadion", "Mozogjunk együtt a friss levegőn."));
        events.add(new Event("Könyvcsere nap", "2026-11-26", "Városi könyvtár", "Hozz egy könyvet, és vigyél haza egy másikat."));
        events.add(new Event("Közös sütés", "2026-11-28", "Közösségi konyha", "Készítsünk együtt finom süteményeket."));
        events.add(new Event("Akusztikus zenei est", "2026-11-30", "Kultúrház", "Élő zene barátságos hangulatban."));
        events.add(new Event("Fotós séta", "2026-12-02", "Belvárosi sétálóutca", "Örökítsd meg a város rejtett szépségeit."));
        events.add(new Event("Adventi kézműves vásár", "2026-12-04", "Fő tér", "Egyedi ajándékok és ünnepi hangulat."));
        events.add(new Event("Közös karácsonyi készülődés", "2026-12-06", "Közösségi ház", "Díszeket készítünk és ünnepi dekorációt alkotunk."));
        events.add(new Event("Jóga a szabadban", "2026-12-08", "Park melletti füves terület", "Lazíts és töltődj fel velünk."));
        events.add(new Event("Közösségi szemétszedés", "2026-12-10", "Városi park bejárata", "Tegyünk együtt a tisztább környezetért."));
        events.add(new Event("Sakkbajnokság", "2026-12-12", "Civil központ", "Barátságos mérkőzések minden tudásszinten."));
        events.add(new Event("Forró csokoládé délután", "2026-12-14", "Hangulatos kávézó", "Beszélgessünk egy finom ital mellett."));
        events.add(new Event("Évzáró közösségi est", "2026-12-18", "Közösségi terem", "Ünnepeljük együtt az év közös élményeit."));

        RecyclerView recyclerView = view.findViewById(R.id.recyclerEvents);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(new EventAdapter(events));

        return view;
    }
}