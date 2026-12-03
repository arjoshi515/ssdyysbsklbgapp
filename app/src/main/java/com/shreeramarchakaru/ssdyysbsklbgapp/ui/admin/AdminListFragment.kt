package com.shreeramarchakaru.ssdyysbsklbgapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AdminContentRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AuthRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.FeedItem
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.HomeBannerItem
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.HomeMenuItem
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.SideMenuItem
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentAdminListBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.launch

class AdminListFragment : BaseFragment() {

    companion object {
        const val TYPE_BANNERS = "banners"
        const val TYPE_QUICK = "quick"
        const val TYPE_SIDE = "side"
        const val TYPE_FEEDS = "feeds"
        const val TYPE_EVENTS = "events"
        private const val ARG_TYPE = "type"

        fun newInstance(type: String) = AdminListFragment().apply {
            arguments = Bundle().apply { putString(ARG_TYPE, type) }
        }
    }

    private var _binding: FragmentAdminListBinding? = null
    private val binding get() = _binding!!
    private val repo by lazy { AdminContentRepository(context = requireContext().applicationContext) }
    private lateinit var type: String
    private var roleid: String = "732"

    private val banners = mutableListOf<HomeBannerItem>()
    private val quick = mutableListOf<HomeMenuItem>()
    private val side = mutableListOf<SideMenuItem>()
    private val feeds = mutableListOf<FeedItem>()

    private val listAdapter = object : RecyclerView.Adapter<VH>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val tv = TextView(parent.context).apply { setPadding(24, 32, 24, 32); textSize = 14f }
            return VH(tv)
        }

        override fun getItemCount(): Int = when (type) {
            TYPE_BANNERS -> banners.size
            TYPE_QUICK -> quick.size
            TYPE_SIDE -> side.size
            TYPE_FEEDS, TYPE_EVENTS -> feeds.size
            else -> 0
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val label = when (type) {
                TYPE_BANNERS -> banners[position].let { "${it.bannerid}: ${it.filename.ifBlank { it.imageurl }}" }
                TYPE_QUICK -> quick[position].let { "${it.code}: ${it.name}" }
                TYPE_SIDE -> side[position].let { "${it.code}: ${it.name}" }
                TYPE_FEEDS, TYPE_EVENTS -> feeds[position].let { "${it.id}: ${it.title}" }
                else -> ""
            }
            (holder.itemView as TextView).text = label
            holder.itemView.setOnClickListener { editAt(position) }
            holder.itemView.setOnLongClickListener {
                removeAt(position)
                true
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        type = arguments?.getString(ARG_TYPE) ?: TYPE_BANNERS
        _binding = FragmentAdminListBinding.inflate(inflater, container, false)
        val title = when (type) {
            TYPE_BANNERS -> R.string.manage_banners
            TYPE_QUICK -> R.string.manage_quick_menu
            TYPE_SIDE -> R.string.manage_side_menu
            TYPE_EVENTS -> R.string.manage_events
            else -> R.string.manage_feeds
        }
        mListener?.onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(title), "")
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvItems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvItems.adapter = listAdapter
        binding.btnAdd.setOnClickListener { addItem() }
        binding.btnSave.setOnClickListener { saveAll() }
        viewLifecycleOwner.lifecycleScope.launch {
            roleid = AuthRepository.getInstance(requireContext()).getCurrentAppUser().roleid
            when (type) {
                TYPE_BANNERS -> {
                    banners.clear()
                    banners.addAll(repo.loadBanners())
                }
                TYPE_QUICK -> {
                    quick.clear()
                    quick.addAll(repo.loadQuickMenu())
                }
                TYPE_SIDE -> {
                    side.clear()
                    side.addAll(repo.loadSideMenu())
                }
                TYPE_FEEDS -> {
                    feeds.clear()
                    feeds.addAll(repo.loadFeeds(roleid))
                }
                TYPE_EVENTS -> {
                    feeds.clear()
                    feeds.addAll(repo.loadEvents())
                }
            }
            listAdapter.notifyDataSetChanged()
        }
    }

    private fun addItem() {
        when (type) {
            TYPE_BANNERS -> banners.add(
                HomeBannerItem(
                    bannerid = System.currentTimeMillis().toString(),
                    filename = "Banner",
                    imageurl = "",
                    order = (banners.size + 1).toString(),
                    roles = "user,admin,superadmin"
                )
            )
            TYPE_QUICK -> quick.add(
                HomeMenuItem(
                    name = "New",
                    code = "M${System.currentTimeMillis() % 100000}",
                    imageurl = "",
                    linkurl = "ALL##REDIRECT##JAPA",
                    order = (quick.size + 1).toString(),
                    linktype = "1",
                    roles = "user,admin,superadmin"
                )
            )
            TYPE_SIDE -> side.add(
                SideMenuItem(
                    name = "New",
                    code = "SM${System.currentTimeMillis() % 100000}",
                    imageurl = "",
                    linkurl = "ALL##REDIRECT##JAPA",
                    order = (side.size + 1).toString(),
                    linktype = "1",
                    roles = "user,admin,superadmin"
                )
            )
            TYPE_FEEDS -> feeds.add(
                FeedItem(
                    id = System.currentTimeMillis() % 100000,
                    title = "New feed",
                    dsec = "",
                    summery = "",
                    imgurl = "",
                    linkurl = "ALL##REDIRECT##FEEDDETAILS",
                    linktype = "1",
                    roles = "user,admin,superadmin"
                )
            )
            TYPE_EVENTS -> feeds.add(
                FeedItem(
                    id = System.currentTimeMillis() % 100000,
                    title = "New event",
                    dsec = "",
                    summery = "",
                    imgurl = "",
                    linkurl = "ALL##REDIRECT##FEEDDETAILS",
                    linktype = "1",
                    roles = ""
                )
            )
        }
        listAdapter.notifyDataSetChanged()
        editAt(listAdapter.itemCount - 1)
    }

    private fun removeAt(position: Int) {
        when (type) {
            TYPE_BANNERS -> if (position in banners.indices) banners.removeAt(position)
            TYPE_QUICK -> if (position in quick.indices) quick.removeAt(position)
            TYPE_SIDE -> if (position in side.indices) side.removeAt(position)
            TYPE_FEEDS, TYPE_EVENTS -> if (position in feeds.indices) feeds.removeAt(position)
        }
        listAdapter.notifyDataSetChanged()
    }

    private fun editAt(position: Int) {
        val box = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        fun field(hint: String, value: String): EditText {
            val et = EditText(requireContext()).apply {
                this.hint = hint
                setText(value)
            }
            box.addView(et)
            return et
        }
        fun suggestLinkUrl(value: String) = AdminSuggestFields.autoComplete(
            requireContext(),
            box,
            getString(R.string.link_url),
            value.ifBlank { "ALL##REDIRECT##JAPA" },
            AdminSuggestFields.REDIRECT_URLS
        )
        fun suggestLinkType(value: String) = AdminSuggestFields.autoComplete(
            requireContext(),
            box,
            getString(R.string.link_type),
            AdminSuggestFields.displayLinkType(requireContext(), value),
            AdminSuggestFields.linkTypeLabels(requireContext())
        )
        val dialogView = ScrollView(requireContext()).apply { addView(box) }
        when (type) {
            TYPE_BANNERS -> {
                val b = banners[position]
                val id = field("bannerid", b.bannerid)
                val name = field("filename", b.filename)
                val url = field(getString(R.string.image_url), b.imageurl)
                val link = suggestLinkUrl(b.url)
                val order = field(getString(R.string.order), b.order)
                val roles = field(getString(R.string.roles_csv), b.roles)
                AlertDialog.Builder(requireContext())
                    .setTitle(R.string.manage_banners)
                    .setView(dialogView)
                    .setPositiveButton(R.string.save_changes) { _, _ ->
                        banners[position] = b.copy(
                            bannerid = id.text.toString().trim(),
                            filename = name.text.toString().trim(),
                            imageurl = url.text.toString().trim(),
                            url = link.text.toString().trim(),
                            order = order.text.toString().trim(),
                            roles = roles.text.toString().trim()
                        )
                        listAdapter.notifyItemChanged(position)
                    }
                    .setNegativeButton(R.string.cancel, null)
                    .show()
            }
            TYPE_QUICK, TYPE_SIDE -> {
                val isSide = type == TYPE_SIDE
                val itemName = if (isSide) side[position].name else quick[position].name
                val itemCode = if (isSide) side[position].code else quick[position].code
                val itemUrl = if (isSide) side[position].imageurl else quick[position].imageurl
                val itemLink = if (isSide) side[position].linkurl else quick[position].linkurl
                val itemOrder = if (isSide) side[position].order else quick[position].order
                val itemType = if (isSide) side[position].linktype else quick[position].linktype
                val itemRoles = if (isSide) side[position].roles else quick[position].roles
                val code = field("code", itemCode)
                val name = field(getString(R.string.feed_title), itemName)
                val url = field(getString(R.string.image_url), itemUrl)
                val link = suggestLinkUrl(itemLink)
                val order = field(getString(R.string.order), itemOrder)
                val linkType = suggestLinkType(itemType)
                val roles = field(getString(R.string.roles_csv), itemRoles)
                AlertDialog.Builder(requireContext())
                    .setTitle(if (isSide) R.string.manage_side_menu else R.string.manage_quick_menu)
                    .setView(dialogView)
                    .setPositiveButton(R.string.save_changes) { _, _ ->
                        if (isSide) {
                            side[position] = side[position].copy(
                                code = code.text.toString().trim(),
                                name = name.text.toString().trim(),
                                imageurl = url.text.toString().trim(),
                                linkurl = link.text.toString().trim(),
                                order = order.text.toString().trim(),
                                linktype = AdminSuggestFields.storedLinkType(linkType.text.toString()),
                                roles = roles.text.toString().trim()
                            )
                        } else {
                            quick[position] = quick[position].copy(
                                code = code.text.toString().trim(),
                                name = name.text.toString().trim(),
                                imageurl = url.text.toString().trim(),
                                linkurl = link.text.toString().trim(),
                                order = order.text.toString().trim(),
                                linktype = AdminSuggestFields.storedLinkType(linkType.text.toString()),
                                roles = roles.text.toString().trim()
                            )
                        }
                        listAdapter.notifyItemChanged(position)
                    }
                    .setNegativeButton(R.string.cancel, null)
                    .show()
            }
            TYPE_FEEDS, TYPE_EVENTS -> {
                val f = feeds[position]
                val id = field("id", f.id.toString())
                val title = field(getString(R.string.feed_title), f.title)
                val desc = field(getString(R.string.feed_desc), f.dsec)
                val summary = field(getString(R.string.feed_summary), f.summery)
                val url = field(getString(R.string.image_url), f.imgurl)
                val link = suggestLinkUrl(f.linkurl)
                val linkType = suggestLinkType(f.linktype)
                val roles = field(getString(R.string.roles_csv), f.roles)
                val dialogTitle =
                    if (type == TYPE_EVENTS) R.string.manage_events else R.string.manage_feeds
                AlertDialog.Builder(requireContext())
                    .setTitle(dialogTitle)
                    .setView(dialogView)
                    .setPositiveButton(R.string.save_changes) { _, _ ->
                        feeds[position] = f.copy(
                            id = id.text.toString().toLongOrNull() ?: f.id,
                            title = title.text.toString().trim(),
                            dsec = desc.text.toString().trim(),
                            summery = summary.text.toString().trim(),
                            imgurl = url.text.toString().trim(),
                            linkurl = link.text.toString().trim(),
                            linktype = AdminSuggestFields.storedLinkType(linkType.text.toString()),
                            roles = roles.text.toString().trim()
                        )
                        listAdapter.notifyItemChanged(position)
                    }
                    .setNegativeButton(R.string.cancel, null)
                    .show()
            }
        }
    }

    private fun saveAll() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                when (type) {
                    TYPE_BANNERS -> repo.saveBanners(banners)
                    TYPE_QUICK -> repo.saveQuickMenu(quick)
                    TYPE_SIDE -> repo.saveSideMenu(side)
                    TYPE_FEEDS -> repo.saveFeeds(roleid, "Feeds & Updates", feeds)
                    TYPE_EVENTS -> repo.saveEvents("Upcoming Events", feeds)
                }
                Toast.makeText(requireContext(), R.string.admin_saved, Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                LogUtils.logException(e)
                Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private class VH(v: View) : RecyclerView.ViewHolder(v)
}
